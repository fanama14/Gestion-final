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

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/mouvements")
@RequiredArgsConstructor
public class MouvementStockController {

    private final MouvementStockService mouvementStockService;
    private final StockService stockService;
    private final ProduitService produitService;
    private final DepotService depotService;
    private final EmplacementService emplacementService;
    private final LotService lotService;
    private final UtilisateurService utilisateurService;
    private final StockValuationService stockValuationService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) Long produitId,
                       @RequestParam(required = false) Long lotId,
                       @RequestParam(required = false) Long typeId,
                       @RequestParam(required = false) Long utilisateurId,
                       @RequestParam(required = false) LocalDate startDate,
                       @RequestParam(required = false) LocalDate endDate) {
        
        List<MvtStock> mouvements;
        if (produitId != null || lotId != null || typeId != null || 
            utilisateurId != null || startDate != null || endDate != null) {
            mouvements = mouvementStockService.searchMouvements(produitId, lotId, typeId, 
                    utilisateurId, startDate, endDate);
        } else {
            mouvements = mouvementStockService.findAll();
        }

        model.addAttribute("mouvements", mouvementStockService.toDtoList(mouvements));
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("lots", lotService.findAll());
        model.addAttribute("types", mouvementStockService.findAllTypes());
        model.addAttribute("utilisateurs", utilisateurService.findAll());
        model.addAttribute("mouvementsJour", mouvementStockService.countMouvementsJour());
        model.addAttribute("mouvementsSemaine", mouvementStockService.countMouvementsSemaine());
        model.addAttribute("mouvementsMois", mouvementStockService.countMouvementsMois());

        return "mouvements/list";
    }

    @GetMapping("/new/entree")
    public String showEntreeForm(Model model) {
        model.addAttribute("mouvement", new MouvementStockCreateDto());
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("stocks", stockService.toDtoList(stockService.findAll()));
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("lots", lotService.findAll());
        model.addAttribute("typeMouvement", "ENTREE");
        return "mouvements/form-entree";
    }

    @PostMapping("/save/entree")
    public String saveEntree(@ModelAttribute MouvementStockCreateDto dto,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = getUtilisateurId(authentication);
            mouvementStockService.creerMouvementEntree(dto, utilisateurId);
            redirectAttributes.addFlashAttribute("success", "Entree de stock enregistree avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/mouvements";
    }

    @GetMapping("/new/sortie")
    public String showSortieForm(Model model) {
        model.addAttribute("stocks", stockService.toDtoList(stockService.findStockDisponible()));
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("methodes", MethodeSortie.values());
        model.addAttribute("typeMouvement", "SORTIE");
        return "mouvements/form-sortie";
    }

    @PostMapping("/save/sortie")
    public String saveSortie(@RequestParam(required = false) Long stockId,
                              @RequestParam Integer quantite,
                              @RequestParam(required = false) String motif,
                              @RequestParam(required = false) String documentReference,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = getUtilisateurId(authentication);
            mouvementStockService.creerMouvementSortie(stockId, quantite, motif, documentReference, utilisateurId);
            redirectAttributes.addFlashAttribute("success", "Sortie de stock enregistree avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/mouvements";
    }

    /**
     * Formulaire de sortie automatique (FIFO/FEFO/LIFO)
     */
    @GetMapping("/new/sortie-auto")
    public String showSortieAutoForm(Model model) {
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("methodes", MethodeSortie.values());
        model.addAttribute("typesValeur", TypeValeurSortie.values());
        model.addAttribute("typeMouvement", "SORTIE_AUTO");
        return "mouvements/form-sortie-auto";
    }

    /**
     * Sortie automatique selon la methode du produit (FIFO/FEFO/LIFO)
     * avec choix du type de valorisation (CMUP ou Cout Reel)
     */
    @PostMapping("/save/sortie-auto")
    public String saveSortieAuto(@RequestParam Long produitId,
                                  @RequestParam Integer quantite,
                                  @RequestParam(required = false) MethodeSortie methodeOverride,
                                  @RequestParam(required = false) TypeValeurSortie typeValeurSortie,
                                  @RequestParam(required = false) String motif,
                                  @RequestParam(required = false) String documentReference,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = getUtilisateurId(authentication);
            List<MvtStock> mouvements;
            
            // Type de valorisation par defaut: Cout Reel
            if (typeValeurSortie == null) {
                typeValeurSortie = TypeValeurSortie.COUT_REEL;
            }
            
            if (methodeOverride != null) {
                // Utiliser la methode specifiee
                mouvements = mouvementStockService.creerMouvementSortieAvecMethode(
                        produitId, quantite, methodeOverride, typeValeurSortie, 
                        motif, documentReference, utilisateurId);
            } else {
                // Utiliser la methode configuree sur le produit
                mouvements = mouvementStockService.creerMouvementSortieAuto(
                        produitId, quantite, motif, documentReference, utilisateurId, typeValeurSortie);
            }
            
            Produit produit = produitService.findById(produitId).orElse(null);
            String methode = methodeOverride != null ? methodeOverride.name() : 
                    (produit != null ? produit.getMethodeSortie().name() : "AUTO");
            
            redirectAttributes.addFlashAttribute("success", 
                    "Sortie automatique (" + methode + " - " + typeValeurSortie + ") enregistree: " 
                    + mouvements.size() + " lot(s) utilise(s)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/mouvements";
    }

    /**
     * API pour obtenir les statistiques CMUP d'un produit
     */
    @GetMapping("/api/cmup/{produitId}")
    @ResponseBody
    public StockValuationService.StockValuationStats getCmupStats(@PathVariable Long produitId) {
        return stockValuationService.getValuationStats(produitId);
    }

    /**
     * API pour obtenir le stock disponible d'un produit
     */
    @GetMapping("/api/stock-disponible/{produitId}")
    @ResponseBody
    public java.util.Map<String, Object> getStockDisponible(@PathVariable Long produitId) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        Integer totalQuantite = stockValuationService.getTotalQuantite(produitId);
        Produit produit = produitService.findById(produitId).orElse(null);
        
        result.put("quantiteDisponible", totalQuantite);
        result.put("methode", produit != null && produit.getMethodeSortie() != null ? 
                produit.getMethodeSortie().name() : "FIFO");
        result.put("methodDescription", produit != null && produit.getMethodeSortie() != null ? 
                produit.getMethodeSortie().getDescription() : "Premier entré, premier sorti");
        
        // Ajouter les details des lots pour visualisation
        List<Stock> stocks = stockService.findByProduitSelonMethodeProduit(produitId);
        List<java.util.Map<String, Object>> lotsDetail = new java.util.ArrayList<>();
        for (Stock stock : stocks) {
            java.util.Map<String, Object> lotInfo = new java.util.HashMap<>();
            lotInfo.put("codeLot", stock.getCodeLot());
            lotInfo.put("quantite", stock.getQuantiteDisponible());
            lotInfo.put("prixUnitaire", stock.getPrixUnitaire());
            lotInfo.put("dateDlc", stock.getDateDlc());
            lotInfo.put("dateCreation", stock.getDateCreation());
            lotsDetail.add(lotInfo);
        }
        result.put("lots", lotsDetail);
        
        return result;
    }

    @GetMapping("/new/ajustement")
    public String showAjustementForm(Model model) {
        model.addAttribute("stocks", stockService.toDtoList(stockService.findAll()));
        model.addAttribute("typeMouvement", "AJUSTEMENT");
        return "mouvements/form-ajustement";
    }

    @PostMapping("/save/ajustement")
    public String saveAjustement(@RequestParam Long stockId,
                                  @RequestParam Integer nouvelleQuantite,
                                  @RequestParam(required = false) String motif,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = getUtilisateurId(authentication);
            mouvementStockService.creerMouvementAjustement(stockId, nouvelleQuantite, motif, utilisateurId);
            redirectAttributes.addFlashAttribute("success", "Ajustement de stock enregistre avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/mouvements";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        MvtStock mouvement = mouvementStockService.findById(id)
                .orElseThrow(() -> new RuntimeException("Mouvement non trouve"));
        model.addAttribute("mouvement", mouvementStockService.toDto(mouvement));
        return "mouvements/view";
    }

    @GetMapping("/historique/produit/{produitId}")
    public String historiqueByProduit(@PathVariable Long produitId, Model model) {
        List<MvtStock> mouvements = mouvementStockService.findByProduit(produitId);
        Produit produit = produitService.findById(produitId).orElse(null);
        model.addAttribute("mouvements", mouvementStockService.toDtoList(mouvements));
        model.addAttribute("titre", "Historique - " + (produit != null ? produit.getLibelle() : ""));
        return "mouvements/historique";
    }

    @GetMapping("/historique/lot/{lotId}")
    public String historiqueByLot(@PathVariable Long lotId, Model model) {
        List<MvtStock> mouvements = mouvementStockService.findByLot(lotId);
        Lot lot = lotService.findById(lotId).orElse(null);
        model.addAttribute("mouvements", mouvementStockService.toDtoList(mouvements));
        model.addAttribute("titre", "Historique - Lot " + (lot != null ? lot.getCodeLot() : ""));
        return "mouvements/historique";
    }

    @GetMapping("/historique/stock/{stockId}")
    public String historiqueByStock(@PathVariable Long stockId, Model model) {
        List<MvtStock> mouvements = mouvementStockService.findByStock(stockId);
        Stock stock = stockService.findById(stockId).orElse(null);
        model.addAttribute("mouvements", mouvementStockService.toDtoList(mouvements));
        model.addAttribute("titre", "Historique - Stock " + (stock != null ? stock.getCodeLot() : ""));
        return "mouvements/historique";
    }

    /**
     * Formulaire entrée avec stock présélectionné
     */
    @GetMapping("/entree")
    public String showEntreeFormWithStock(@RequestParam(required = false) Long stockId, Model model) {
        MouvementStockCreateDto dto = new MouvementStockCreateDto();
        if (stockId != null) {
            dto.setStockId(stockId);
        }
        model.addAttribute("mouvement", dto);
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("stocks", stockService.toDtoList(stockService.findAll()));
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("lots", lotService.findAll());
        model.addAttribute("typeMouvement", "ENTREE");
        model.addAttribute("selectedStockId", stockId);
        return "mouvements/form-entree";
    }

    /**
     * Formulaire sortie avec stock présélectionné
     */
    @GetMapping("/sortie")
    public String showSortieFormWithStock(@RequestParam(required = false) Long stockId, Model model) {
        model.addAttribute("stocks", stockService.toDtoList(stockService.findStockDisponible()));
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("methodes", MethodeSortie.values());
        model.addAttribute("typeMouvement", "SORTIE");
        model.addAttribute("selectedStockId", stockId);
        return "mouvements/form-sortie";
    }

    /**
     * Formulaire ajustement avec stock présélectionné
     */
    @GetMapping("/ajustement")
    public String showAjustementFormWithStock(@RequestParam(required = false) Long stockId, Model model) {
        model.addAttribute("stocks", stockService.toDtoList(stockService.findAll()));
        model.addAttribute("typeMouvement", "AJUSTEMENT");
        model.addAttribute("selectedStockId", stockId);
        return "mouvements/form-ajustement";
    }

    private Long getUtilisateurId(Authentication authentication) {
        if (authentication != null) {
            return utilisateurService.findByEmail(authentication.getName())
                    .map(Utilisateur::getId)
                    .orElse(1L);
        }
        return 1L;
    }
}
