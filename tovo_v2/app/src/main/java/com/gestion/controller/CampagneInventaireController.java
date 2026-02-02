package com.gestion.controller;

import com.gestion.entity.*;
import com.gestion.repository.*;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/inventaires/campagnes")
@RequiredArgsConstructor
public class CampagneInventaireController {

    private final CampagneInventaireService campagneService;
    private final DepotService depotService;
    private final ProduitService produitService;
    private final UtilisateurService utilisateurService;
    private final StatutCampagneRepository statutCampagneRepository;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(required = false) Long id,
                       @RequestParam(required = false) String description,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                       @RequestParam(required = false) Long statutId,
                       @RequestParam(required = false) Long depotId,
                       @RequestParam(required = false) Long createurId,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "DESC") String sortDir,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40 ou est MAGASINIER
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> (r.getValeur() != null && r.getValeur() > 40) || "MAGASINIER".equals(r.getLibelle()));
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions pour accéder aux campagnes");
                return "redirect:/dashboard";
            }
            
            // Créer la pagination avec tri
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), "id");
            Pageable pageable = PageRequest.of(page, 10, sort);
            
            // Recherche avec critères
            Page<CampagneInventaire> campagnesPage = campagneService.searchByCriteria(
                id, description, dateDebut, dateFin, statutId, depotId, createurId, pageable
            );
            
            // Données pour les dropdowns
            List<StatutCampagne> statuts = statutCampagneRepository.findAll();
            List<Depot> depots = depotService.findAll();
            List<Utilisateur> utilisateurs = utilisateurService.findAll();
            
            model.addAttribute("campagnes", campagnesPage.getContent());
            model.addAttribute("currentPage", campagnesPage.getNumber());
            model.addAttribute("totalPages", campagnesPage.getTotalPages());
            model.addAttribute("totalItems", campagnesPage.getTotalElements());
            model.addAttribute("sortDir", sortDir);
            
            // Filtres
            model.addAttribute("statuts", statuts);
            model.addAttribute("depots", depots);
            model.addAttribute("utilisateurs", utilisateurs);
            model.addAttribute("filterId", id);
            model.addAttribute("filterDescription", description);
            model.addAttribute("filterDateDebut", dateDebut);
            model.addAttribute("filterDateFin", dateFin);
            model.addAttribute("filterStatutId", statutId);
            model.addAttribute("filterDepotId", depotId);
            model.addAttribute("filterCreateurId", createurId);
            
            return "inventaires/campagnes/list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/new")
    public String showCreateForm(@AuthenticationPrincipal UserDetails userDetails,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions pour créer une campagne");
                return "redirect:/inventaires/campagnes";
            }
            
            model.addAttribute("campagne", new CampagneInventaire());
            model.addAttribute("depots", depotService.findAll());
            model.addAttribute("produits", produitService.findAll());
            return "inventaires/campagnes/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/inventaires/campagnes";
        }
    }

    @PostMapping("/save")
    public String save(@ModelAttribute CampagneInventaire campagne,
                       @RequestParam(value = "depotIds", required = false) List<Long> depotIds,
                       @RequestParam(value = "produitIds", required = false) List<Long> produitIds,
                       @AuthenticationPrincipal UserDetails userDetails,
                       RedirectAttributes redirectAttributes) {
        try {
            if (depotIds == null || depotIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Veuillez sélectionner au moins un dépôt");
                return "redirect:/inventaires/campagnes/new";
            }

            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions pour créer une campagne");
                return "redirect:/inventaires/campagnes";
            }

            campagneService.creerCampagne(campagne, depotIds, produitIds, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Campagne créée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/inventaires/campagnes/new";
        }
        return "redirect:/inventaires/campagnes";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id,
                       @AuthenticationPrincipal UserDetails userDetails,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40 ou est MAGASINIER
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> (r.getValeur() != null && r.getValeur() > 40) || "MAGASINIER".equals(r.getLibelle()));
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions pour accéder aux campagnes");
                return "redirect:/dashboard";
            }
            
            CampagneInventaire campagne = campagneService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Campagne non trouvée"));
            
            long totalComptages = campagneService.countComptages(campagne);
            long comptagesEffectues = campagneService.countComptagesEffectues(campagne);
            
            model.addAttribute("campagne", campagne);
            model.addAttribute("totalComptages", totalComptages);
            model.addAttribute("comptagesEffectues", comptagesEffectues);
            return "inventaires/campagnes/view";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/inventaires/campagnes";
        }
    }

    @PostMapping("/{id}/fermer")
    public String fermer(@PathVariable Long id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions pour fermer une campagne");
                return "redirect:/inventaires/campagnes/" + id;
            }
            
            campagneService.fermerCampagne(id);
            redirectAttributes.addFlashAttribute("success", "Campagne fermée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/inventaires/campagnes/" + id;
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que l'utilisateur a un rôle avec valeur > 40
            boolean hasPermission = utilisateur.getRoles().stream()
                    .anyMatch(r -> r.getValeur() != null && r.getValeur() > 40);
            
            if (!hasPermission) {
                redirectAttributes.addFlashAttribute("error", "Accès refusé : vous n'avez pas les permissions pour annuler une campagne");
                return "redirect:/inventaires/campagnes";
            }
            
            campagneService.annulerCampagne(id);
            redirectAttributes.addFlashAttribute("success", "Campagne annulée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/inventaires/campagnes";
    }
}
