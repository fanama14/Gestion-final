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
@RequestMapping("/inventaires/ajustements")
@RequiredArgsConstructor
public class AjustementStockController {

    private final AjustementStockService ajustementService;
    private final CampagneInventaireService campagneService;
    private final UtilisateurService utilisateurService;

    @GetMapping("/campagne/{campagneId}")
    public String listByCampagne(@PathVariable Long campagneId, Model model) {
        CampagneInventaire campagne = campagneService.findById(campagneId)
                .orElseThrow(() -> new RuntimeException("Campagne non trouvée"));
        
        List<AjustementStock> ajustements = ajustementService.findByCampagneId(campagneId);

        model.addAttribute("campagne", campagne);
        model.addAttribute("ajustements", ajustements);
        return "inventaires/ajustements/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        AjustementStock ajustement = ajustementService.findById(id)
                .orElseThrow(() -> new RuntimeException("Ajustement non trouvé"));
        
        Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                .orElse(null);

        // Vérifier si l'utilisateur peut valider (séparation des tâches)
        boolean peutValider = utilisateur != null 
                && !ajustement.getProposePar().getId().equals(utilisateur.getId())
                && "PROPOSE".equals(ajustement.getStatut().getLibelle());

        Long campagneId = ajustement.getEcart().getComptage().getCampagne().getId();
        
        model.addAttribute("ajustement", ajustement);
        model.addAttribute("peutValider", peutValider);
        model.addAttribute("campagneId", campagneId);
        return "inventaires/ajustements/view";
    }

    @PostMapping("/{id}/valider")
    public String valider(@PathVariable Long id,
                         @RequestParam(value = "justification", required = false) String justification,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        try {
            Utilisateur validateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = validateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions nécessaires");
                return "redirect:/inventaires/campagnes";
            }

            ajustementService.validerAjustement(id, justification, validateur);
            redirectAttributes.addFlashAttribute("success", "Ajustement validé et stock mis à jour");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/inventaires/ajustements/" + id;
    }

    @PostMapping("/{id}/rejeter")
    public String rejeter(@PathVariable Long id,
                         @RequestParam("commentaire") String commentaire,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        try {
            Utilisateur validateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = validateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions nécessaires");
                return "redirect:/inventaires/campagnes";
            }

            ajustementService.rejeterAjustement(id, commentaire, validateur);
            redirectAttributes.addFlashAttribute("success", "Ajustement rejeté");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/inventaires/ajustements/" + id;
    }
}
