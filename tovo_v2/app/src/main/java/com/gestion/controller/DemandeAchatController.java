package com.gestion.controller;

import com.gestion.entity.Article;
import com.gestion.entity.DemandeAchat;
import com.gestion.entity.DemandeAchatLigne;
import com.gestion.entity.Utilisateur;
import com.gestion.service.ArticleService;
import com.gestion.service.DemandeAchatService;
import com.gestion.service.UrgenceDemandeService;
import com.gestion.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/demandes-achat")
@RequiredArgsConstructor
public class DemandeAchatController {

    private final DemandeAchatService demandeAchatService;
    private final ArticleService articleService;
    private final UtilisateurService utilisateurService;
    private final UrgenceDemandeService urgenceDemandeService;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @GetMapping
    public String list(@RequestParam(required = false) Long idMin,
                      @RequestParam(required = false) Long idMax,
                      @RequestParam(required = false) String description,
                      @RequestParam(required = false) Long demandeurId,
                      @RequestParam(required = false) String dateDebut,
                      @RequestParam(required = false) String dateFin,
                      @RequestParam(required = false) Integer statut,
                      @RequestParam(required = false) Long urgenceId,
                      @RequestParam(required = false, defaultValue = "date_desc") String orderBy,
                      @RequestParam(required = false, defaultValue = "0") int page,
                      @RequestParam(required = false, defaultValue = "10") int size,
                      Model model, Authentication authentication) {
        
        // Convertir les chaînes vides en null pour les dates
        if (dateDebut != null && dateDebut.trim().isEmpty()) {
            dateDebut = null;
        }
        if (dateFin != null && dateFin.trim().isEmpty()) {
            dateFin = null;
        }
        
        // Créer le Pageable
        Pageable pageable = PageRequest.of(page, size);
        
        Page<DemandeAchat> demandesPage = demandeAchatService.findWithFilters(idMin, idMax, description, demandeurId, dateDebut, dateFin, statut, urgenceId, orderBy, pageable);
        model.addAttribute("demandes", demandesPage.getContent());
        model.addAttribute("page", demandesPage);
        
        Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("currentUser", utilisateur);
        
        // Données pour les dropdowns de filtres
        model.addAttribute("utilisateurs", utilisateurService.findAll());
        model.addAttribute("urgences", urgenceDemandeService.findAll());
        
        // Valeurs des filtres pour pré-remplir le formulaire
        model.addAttribute("filterIdMin", idMin);
        model.addAttribute("filterIdMax", idMax);
        model.addAttribute("filterDescription", description);
        model.addAttribute("filterDemandeurId", demandeurId);
        model.addAttribute("filterDateDebut", dateDebut);
        model.addAttribute("filterDateFin", dateFin);
        model.addAttribute("filterStatut", statut);
        model.addAttribute("filterUrgenceId", urgenceId);
        model.addAttribute("orderBy", orderBy);
        model.addAttribute("size", size);
        
        return "demandes-achat/list";
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("demande", new DemandeAchat());
        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("urgences", urgenceDemandeService.findAll());
        return "demandes-achat/form";
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        DemandeAchat demande = demandeAchatService.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        model.addAttribute("demande", demande);
        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("urgences", urgenceDemandeService.findAll());
        return "demandes-achat/form";
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @PostMapping("/save")
    public String save(@ModelAttribute DemandeAchat demande, 
                       @RequestParam(required = false) Long idUrgence,
                       @RequestParam(required = false) String action,
                       @RequestParam Map<String, String> allParams,
                       Authentication authentication, 
                       RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            demande.setUtilisateur(utilisateur);
            
            // Traiter les lignes d'articles
            List<DemandeAchatLigne> lignes = new ArrayList<>();
            int index = 0;
            while (allParams.containsKey("lignes[" + index + "].article.id")) {
                String articleIdStr = allParams.get("lignes[" + index + "].article.id");
                String quantiteStr = allParams.get("lignes[" + index + "].quantite");
                
                if (articleIdStr != null && !articleIdStr.isEmpty() && quantiteStr != null && !quantiteStr.isEmpty()) {
                    Long articleId = Long.parseLong(articleIdStr);
                    Integer quantite = Integer.parseInt(quantiteStr);
                    
                    Article article = articleService.findById(articleId)
                            .orElseThrow(() -> new RuntimeException("Article non trouvé: " + articleId));
                    
                    DemandeAchatLigne ligne = DemandeAchatLigne.builder()
                            .article(article)
                            .quantite(quantite)
                            .demandeAchat(demande)
                            .build();
                    lignes.add(ligne);
                }
                index++;
            }
            
            if (lignes.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Vous devez ajouter au moins un article");
                return "redirect:/demandes-achat/new";
            }
            
            demande.setLignes(lignes);
            
            // Définir l'urgence depuis l'ID passé
            if (idUrgence != null) {
                demande.setUrgence(urgenceDemandeService.findById(idUrgence)
                    .orElseThrow(() -> new RuntimeException("Urgence non trouvée")));
            }
            
            DemandeAchat saved = demandeAchatService.save(demande);
            
            // Si action = "soumettre", on soumet directement pour validation
            if ("soumettre".equals(action)) {
                demandeAchatService.soumettre(saved.getId(), utilisateur);
                redirectAttributes.addFlashAttribute("success", 
                    "Demande enregistrée et soumise pour validation. Les responsables ont été notifiés.");
            } else {
                redirectAttributes.addFlashAttribute("success", "Demande enregistrée en brouillon");
            }
            
            // Rediriger vers le dashboard au lieu de la liste (pour éviter le 403 pour les MAGASINIER)
            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur : " + e.getMessage());
            return "redirect:/demandes-achat/new";
        }
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model, Authentication authentication) {
        DemandeAchat demande = demandeAchatService.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        model.addAttribute("demande", demande);
        Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("currentUser", utilisateur);
        return "demandes-achat/view";
    }

    @PostMapping("/soumettre/{id}")
    public String soumettre(@PathVariable Long id, Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            demandeAchatService.soumettre(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Demande soumise pour validation");
            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/demandes-achat/edit/" + id;
        }
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @PostMapping("/valider/{id}")
    public String valider(@PathVariable Long id, 
                          @RequestParam(required = false) String commentaire,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            demandeAchatService.valider(id, utilisateur, true, commentaire);
            redirectAttributes.addFlashAttribute("success", "Demande approuvée avec succès");
            return "redirect:/demandes-achat";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/demandes-achat/view/" + id;
        }
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @PostMapping("/rejeter/{id}")
    public String rejeter(@PathVariable Long id,
                          @RequestParam(required = false) String commentaire,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            demandeAchatService.valider(id, utilisateur, false, commentaire);
            redirectAttributes.addFlashAttribute("success", "Demande rejetée");
            return "redirect:/demandes-achat";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/demandes-achat/view/" + id;
        }
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')")
    @GetMapping("/a-valider")
    public String aValider(Model model) {
        model.addAttribute("demandes", demandeAchatService.findByStatut(1)); // En attente
        return "demandes-achat/a-valider";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        demandeAchatService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Demande supprimée avec succès");
        return "redirect:/demandes-achat";
    }
}
