package com.gestion.controller;

import com.gestion.entity.*;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/inventaires/comptages")
@RequiredArgsConstructor
public class ComptageInventaireController {

    private final ComptageInventaireService comptageService;
    private final CampagneInventaireService campagneService;
    private final UtilisateurService utilisateurService;

    @GetMapping("/campagne/{campagneId}")
    public String listByCampagne(@PathVariable Long campagneId, Model model) {
        CampagneInventaire campagne = campagneService.findById(campagneId)
                .orElseThrow(() -> new RuntimeException("Campagne non trouvée"));
        
        List<ComptageInventaire> comptages = comptageService.findByCampagneId(campagneId);
        List<ComptageInventaire> comptagesNonEffectues = comptageService.findComptagesNonEffectues(campagneId);
        List<ComptageInventaire> comptagesEffectues = comptageService.findComptagesEffectues(campagneId);

        model.addAttribute("campagne", campagne);
        model.addAttribute("comptages", comptages);
        model.addAttribute("comptagesNonEffectues", comptagesNonEffectues);
        model.addAttribute("comptagesEffectues", comptagesEffectues);
        return "inventaires/comptages/list";
    }

    @GetMapping("/{id}/saisir")
    public String showSaisieForm(@PathVariable Long id, 
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur est MAGASINIER ou ADMIN
            boolean isMagasinierOrAdmin = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getLibelle().equals("MAGASINIER") || r.getLibelle().equals("ADMIN"));
            
            if (!isMagasinierOrAdmin) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : seuls les magasiniers peuvent saisir les comptages");
                return "redirect:/inventaires/campagnes";
            }
            
            ComptageInventaire comptage = comptageService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Comptage non trouvé"));
            
            if (comptage.getQuantiteReelle() != null) {
                model.addAttribute("error", "Ce comptage a déjà été effectué");
            }

            model.addAttribute("comptage", comptage);
            return "inventaires/comptages/saisie";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/inventaires/campagnes";
        }
    }

    @PostMapping("/{id}/enregistrer")
    public String enregistrerComptage(@PathVariable Long id,
                                      @RequestParam("quantiteReelle") Integer quantiteReelle,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur est MAGASINIER ou ADMIN
            boolean isMagasinierOrAdmin = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getLibelle().equals("MAGASINIER") || r.getLibelle().equals("ADMIN"));
            
            if (!isMagasinierOrAdmin) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : seuls les magasiniers peuvent enregistrer les comptages");
                return "redirect:/inventaires/campagnes";
            }

            ComptageInventaire comptage = comptageService.enregistrerComptage(id, quantiteReelle, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Comptage enregistré avec succès");
            return "redirect:/inventaires/comptages/campagne/" + comptage.getCampagne().getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/inventaires/comptages/" + id + "/saisir";
        }
    }
}
