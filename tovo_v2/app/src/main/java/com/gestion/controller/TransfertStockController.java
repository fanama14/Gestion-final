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

import java.util.List;

@Controller
@RequestMapping("/transferts")
@RequiredArgsConstructor
public class TransfertStockController {

    private final TransfertStockService transfertStockService;
    private final StockService stockService;
    private final EmplacementService emplacementService;
    private final DepotService depotService;
    private final UtilisateurService utilisateurService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String statut) {
        
        List<TransfertStock> transferts;
        String titre = "Transferts de stock";
        
        if (statut != null && !statut.isEmpty()) {
            transferts = transfertStockService.findByStatut(statut);
            titre = "Transferts - " + statut;
        } else {
            transferts = transfertStockService.findAll();
        }

        model.addAttribute("transferts", transfertStockService.toDtoList(transferts));
        model.addAttribute("titre", titre);
        
        // Statistiques par statut
        model.addAttribute("transfertsEnAttente", transfertStockService.countByStatut("EN_ATTENTE"));
        model.addAttribute("transfertsEnCours", transfertStockService.countByStatut("EN_COURS"));
        model.addAttribute("transfertsTermines", transfertStockService.countByStatut("TERMINE"));
        model.addAttribute("transfertsAnnules", transfertStockService.countByStatut("ANNULE"));

        return "transferts/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long stockId, Model model) {
        model.addAttribute("stocks", stockService.toDtoList(stockService.findStockDisponible()));
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("emplacements", emplacementService.findActifs());
        model.addAttribute("selectedStockId", stockId);
        return "transferts/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long stockId,
                       @RequestParam Long emplacementSourceId,
                       @RequestParam Long emplacementDestinationId,
                       @RequestParam Integer quantite,
                       @RequestParam(required = false) String motif,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = getUtilisateurId(authentication);
            transfertStockService.creerTransfert(stockId, emplacementSourceId, 
                    emplacementDestinationId, quantite, motif, utilisateurId);
            redirectAttributes.addFlashAttribute("success", "Transfert cree avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/transferts";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        TransfertStock transfert = transfertStockService.findById(id)
                .orElseThrow(() -> new RuntimeException("Transfert non trouve"));
        model.addAttribute("transfert", transfertStockService.toDto(transfert));
        return "transferts/view";
    }

    @PostMapping("/valider/{id}")
    public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transfertStockService.validerTransfert(id);
            redirectAttributes.addFlashAttribute("success", "Transfert valide avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/transferts";
    }

    @PostMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transfertStockService.annulerTransfert(id);
            redirectAttributes.addFlashAttribute("success", "Transfert annule avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/transferts";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transfertStockService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Transfert supprime avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/transferts";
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
