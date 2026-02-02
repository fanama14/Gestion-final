package com.gestion.controller;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    private final ProduitService produitService;
    private final DepotService depotService;
    private final EmplacementService emplacementService;
    private final LotService lotService;
    private final MouvementStockService mouvementStockService;
    private final UtilisateurService utilisateurService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) Long produitId,
                       @RequestParam(required = false) Long depotId,
                       @RequestParam(required = false) Long emplacementId,
                       @RequestParam(required = false) Long lotId,
                       @RequestParam(required = false) String codeLot,
                       @RequestParam(required = false) String statut,
                       @RequestParam(required = false) Boolean stockDisponible,
                       @RequestParam(required = false) Boolean stockReserve,
                       @RequestParam(required = false) Boolean stockExpire,
                       @RequestParam(required = false) Boolean stockProcheDlc,
                       @RequestParam(required = false) Boolean stockBas,
                       @RequestParam(required = false) Boolean stockBloque) {
        
        StockFilterDto filter = StockFilterDto.builder()
                .produitId(produitId)
                .depotId(depotId)
                .emplacementId(emplacementId)
                .lotId(lotId)
                .codeLot(codeLot)
                .statut(statut)
                .stockDisponible(stockDisponible)
                .stockReserve(stockReserve)
                .stockExpire(stockExpire)
                .stockProcheDlc(stockProcheDlc)
                .stockBas(stockBas)
                .stockBloque(stockBloque)
                .build();

        List<Stock> stocks;
        if (hasAnyFilter(filter)) {
            stocks = stockService.findWithFilters(filter);
        } else {
            stocks = stockService.findAll();
        }

        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("filter", filter);
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("lots", lotService.findAll());
        model.addAttribute("statistiques", stockService.getStatistiques());

        return "stocks/list";
    }

    private boolean hasAnyFilter(StockFilterDto filter) {
        return filter.getProduitId() != null || filter.getDepotId() != null ||
               filter.getEmplacementId() != null || filter.getLotId() != null ||
               (filter.getCodeLot() != null && !filter.getCodeLot().isEmpty()) ||
               (filter.getStatut() != null && !filter.getStatut().isEmpty()) ||
               Boolean.TRUE.equals(filter.getStockDisponible()) ||
               Boolean.TRUE.equals(filter.getStockReserve()) ||
               Boolean.TRUE.equals(filter.getStockExpire()) ||
               Boolean.TRUE.equals(filter.getStockProcheDlc()) ||
               Boolean.TRUE.equals(filter.getStockBas()) ||
               Boolean.TRUE.equals(filter.getStockBloque());
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("stock", new Stock());
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("lots", lotService.findAll());
        return "stocks/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Stock stock = stockService.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));
        model.addAttribute("stock", stock);
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("lots", lotService.findAll());
        return "stocks/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Stock stock,
                       @RequestParam(name = "produit.id", required = false) Long produitId,
                       @RequestParam(name = "emplacement.id", required = false) Long emplacementId,
                       @RequestParam(name = "lot.id", required = false) Long lotId,
                       RedirectAttributes redirectAttributes) {
        
        if (produitId != null) {
            produitService.findById(produitId).ifPresent(stock::setProduit);
        }
        if (emplacementId != null) {
            emplacementService.findById(emplacementId).ifPresent(stock::setEmplacement);
        }
        if (lotId != null) {
            lotService.findById(lotId).ifPresent(stock::setLot);
        }
        
        if (stock.getPrixUnitaire() == null && stock.getProduit() != null) {
            Produit produit = stock.getProduit();
            stock.setPrixUnitaire(produit.getPrix());
        }
        
        stockService.save(stock);
        redirectAttributes.addFlashAttribute("success", "Stock enregistre avec succes");
        return "redirect:/stocks";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        stockService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Stock supprime avec succes");
        return "redirect:/stocks";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Stock stock = stockService.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));
        model.addAttribute("stock", stockService.toDto(stock));
        model.addAttribute("stockEntity", stock);
        model.addAttribute("mouvements", mouvementStockService.toDtoList(
                mouvementStockService.findByStock(id)));
        return "stocks/view";
    }

    // Stocks disponibles
    @GetMapping("/disponibles")
    public String stocksDisponibles(Model model) {
        List<Stock> stocks = stockService.findStockDisponible();
        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("titre", "Stocks disponibles");
        model.addAttribute("statistiques", stockService.getStatistiques());
        return "stocks/list-filtered";
    }

    // Stocks reserves
    @GetMapping("/reserves")
    public String stocksReserves(Model model) {
        List<Stock> stocks = stockService.findStockReserve();
        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("titre", "Stocks reserves");
        model.addAttribute("statistiques", stockService.getStatistiques());
        return "stocks/list-filtered";
    }

    // Stocks expires
    @GetMapping("/expires")
    public String stocksExpires(Model model) {
        List<Stock> stocks = stockService.findStockExpire();
        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("titre", "Stocks expires");
        model.addAttribute("statistiques", stockService.getStatistiques());
        return "stocks/list-filtered";
    }

    // Stocks proche DLC
    @GetMapping("/proche-dlc")
    public String stocksProcheDlc(Model model, @RequestParam(defaultValue = "30") int jours) {
        List<Stock> stocks = stockService.findStockProcheDlc(jours);
        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("titre", "Stocks proche DLC (" + jours + " jours)");
        model.addAttribute("jours", jours);
        model.addAttribute("statistiques", stockService.getStatistiques());
        return "stocks/list-filtered";
    }

    // Stocks bas
    @GetMapping("/bas")
    public String stocksBas(Model model) {
        List<Stock> stocks = stockService.findStockBas();
        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("titre", "Stocks bas (alerte)");
        model.addAttribute("statistiques", stockService.getStatistiques());
        return "stocks/list-filtered";
    }

    // Stocks critiques
    @GetMapping("/critiques")
    public String stocksCritiques(Model model) {
        List<Stock> stocks = stockService.findStockCritique();
        model.addAttribute("stocks", stockService.toDtoList(stocks));
        model.addAttribute("titre", "Stocks critiques");
        model.addAttribute("statistiques", stockService.getStatistiques());
        return "stocks/list-filtered";
    }

    // Tableau de bord stocks
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("statistiques", stockService.getStatistiques());
        model.addAttribute("stocksExpires", stockService.toDtoList(stockService.findStockExpire()));
        model.addAttribute("stocksProcheDlc", stockService.toDtoList(stockService.findStockProcheDlc(30)));
        model.addAttribute("stocksBas", stockService.toDtoList(stockService.findStockBas()));
        model.addAttribute("stocksCritiques", stockService.toDtoList(stockService.findStockCritique()));
        model.addAttribute("derniersMouvements", mouvementStockService.findRecentMouvements(10));
        return "stocks/dashboard";
    }

    // API pour recuperer les emplacements par depot (AJAX)
    @GetMapping("/api/emplacements/{depotId}")
    @ResponseBody
    public List<EmplacementDto> getEmplacementsByDepot(@PathVariable Long depotId) {
        return emplacementService.toDtoList(emplacementService.findByDepotActifs(depotId));
    }

    // Bloquer les stocks expires
    @PostMapping("/bloquer-expires")
    public String bloquerStocksExpires(RedirectAttributes redirectAttributes) {
        stockService.bloquerStocksExpires();
        redirectAttributes.addFlashAttribute("success", "Stocks expires bloques avec succes");
        return "redirect:/stocks";
    }
}
