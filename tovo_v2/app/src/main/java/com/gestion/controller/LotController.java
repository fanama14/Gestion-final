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
@RequestMapping("/lots")
@RequiredArgsConstructor
public class LotController {

    private final LotService lotService;
    private final ProduitService produitService;
    private final UtilisateurService utilisateurService;
    private final StockService stockService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) Long produitId,
                       @RequestParam(required = false) String codeLot,
                       @RequestParam(required = false) Boolean bloque,
                       @RequestParam(required = false) Boolean bloques,
                       @RequestParam(required = false) Boolean expires,
                       @RequestParam(required = false) Boolean procheDlc) {
        
        List<Lot> lots;
        String titre = "Gestion des lots";
        
        if (Boolean.TRUE.equals(bloques) || Boolean.TRUE.equals(bloque)) {
            lots = lotService.findLotsBloques();
            titre = "Lots bloques";
        } else if (Boolean.FALSE.equals(bloque)) {
            lots = lotService.findLotsActifs();
            titre = "Lots actifs";
        } else if (Boolean.TRUE.equals(expires)) {
            lots = lotService.findLotsExpires();
            titre = "Lots expires";
        } else if (Boolean.TRUE.equals(procheDlc)) {
            lots = lotService.findLotsProcheDlc(30);
            titre = "Lots proche DLC";
        } else if (produitId != null) {
            lots = lotService.findByProduit(produitId);
            Produit produit = produitService.findById(produitId).orElse(null);
            titre = "Lots - " + (produit != null ? produit.getLibelle() : "");
        } else if (codeLot != null && !codeLot.isEmpty()) {
            lots = lotService.findByCodeLotContaining(codeLot);
            titre = "Recherche: " + codeLot;
        } else {
            lots = lotService.findAll();
        }

        model.addAttribute("lots", lotService.toDtoList(lots));
        model.addAttribute("titre", titre);
        model.addAttribute("produits", produitService.findAllActifs());
        
        // Statistiques
        long totalLots = lotService.count();
        long lotsBloques = lotService.countBloques();
        long lotsExpires = lotService.countExpires();
        long lotsActifs = totalLots - lotsBloques;
        
        model.addAttribute("totalLots", totalLots);
        model.addAttribute("lotsActifs", lotsActifs);
        model.addAttribute("lotsBloques", lotsBloques);
        model.addAttribute("lotsExpires", lotsExpires);
        
        // Filtres actuels
        model.addAttribute("produitId", produitId);
        model.addAttribute("codeLot", codeLot);
        model.addAttribute("bloque", bloque);

        return "lots/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("lot", new Lot());
        model.addAttribute("produits", produitService.findAllActifs());
        return "lots/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Lot lot = lotService.findById(id)
                .orElseThrow(() -> new RuntimeException("Lot non trouve"));
        model.addAttribute("lot", lot);
        model.addAttribute("produits", produitService.findAllActifs());
        return "lots/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Lot lot,
                       @RequestParam(name = "produit.id", required = false) Long produitId,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        
        if (produitId != null) {
            produitService.findById(produitId).ifPresent(lot::setProduit);
        }
        
        if (lot.getId() == null && authentication != null) {
            utilisateurService.findByEmail(authentication.getName())
                    .ifPresent(lot::setUtilisateur);
        }
        
        lotService.save(lot);
        redirectAttributes.addFlashAttribute("success", "Lot enregistre avec succes");
        return "redirect:/lots";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        lotService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Lot supprime avec succes");
        return "redirect:/lots";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Lot lot = lotService.findById(id)
                .orElseThrow(() -> new RuntimeException("Lot non trouve"));
        model.addAttribute("lot", lotService.toDto(lot));
        model.addAttribute("lotEntity", lot);
        // Ajouter les stocks associes au lot
        List<Stock> stocks = stockService.findByLot(id);
        model.addAttribute("stocks", stocks.stream().map(stockService::toDto).toList());
        return "lots/view";
    }

    @PostMapping("/bloquer/{id}")
    public String bloquer(@PathVariable Long id,
                          @RequestParam(required = false) String motif,
                          RedirectAttributes redirectAttributes) {
        try {
            lotService.bloquerLot(id, motif != null ? motif : "Blocage manuel");
            redirectAttributes.addFlashAttribute("success", "Lot bloque avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/lots";
    }

    @PostMapping("/debloquer/{id}")
    public String debloquer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            lotService.debloquerLot(id);
            redirectAttributes.addFlashAttribute("success", "Lot debloque avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/lots";
    }

    @PostMapping("/bloquer-expires")
    public String bloquerExpires(RedirectAttributes redirectAttributes) {
        lotService.bloquerLotsExpires();
        redirectAttributes.addFlashAttribute("success", "Lots expires bloques avec succes");
        return "redirect:/lots";
    }
}
