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
@RequestMapping("/inventaires/ecarts")
@RequiredArgsConstructor
public class EcartInventaireController {

    private final EcartInventaireService ecartService;
    private final CampagneInventaireService campagneService;
    private final UtilisateurService utilisateurService;

    @GetMapping("/campagne/{campagneId}")
    public String listByCampagne(@PathVariable Long campagneId, Model model) {
        CampagneInventaire campagne = campagneService.findById(campagneId)
                .orElseThrow(() -> new RuntimeException("Campagne non trouvée"));
        
        List<EcartInventaire> ecarts = ecartService.findByCampagneIdWithEcart(campagneId);

        model.addAttribute("campagne", campagne);
        model.addAttribute("ecarts", ecarts);
        return "inventaires/ecarts/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        EcartInventaire ecart = ecartService.findById(id)
                .orElseThrow(() -> new RuntimeException("Écart non trouvé"));
        
        model.addAttribute("ecart", ecart);
        return "inventaires/ecarts/view";
    }

    @PostMapping("/{id}/justifier")
    public String justifier(@PathVariable Long id,
                           @RequestParam("justification") String justification,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions nécessaires");
                return "redirect:/inventaires/campagnes";
            }
            
            ecartService.justifierEcart(id, justification);
            redirectAttributes.addFlashAttribute("success", "Écart justifié avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/inventaires/ecarts/" + id;
    }
}
