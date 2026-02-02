package com.gestion.controller;

import com.gestion.entity.BonCommande;
import com.gestion.entity.Fournisseur;
import com.gestion.entity.Utilisateur;
import com.gestion.repository.FactureFournisseurRepository;
import com.gestion.service.BonCommandeService;
import com.gestion.service.DemandeAchatService;
import com.gestion.service.FournisseurService;
import com.gestion.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;


@Controller
@RequestMapping("/bons-commande")
@RequiredArgsConstructor
public class BonCommandeController {

    private final BonCommandeService bonCommandeService;
    private final FournisseurService fournisseurService;
    private final DemandeAchatService demandeAchatService;
    private final UtilisateurService utilisateurService;
    private final com.gestion.service.BonReceptionService bonReceptionService;
    private final com.gestion.service.PdfService pdfService;
    private final FactureFournisseurRepository factureFournisseurRepository;

    @GetMapping
    public String list(@RequestParam(required = false) Long fournisseurId,
                      @RequestParam(required = false) String dateDebut,
                      @RequestParam(required = false) String dateFin,
                      @RequestParam(required = false) Integer statut,
                      @RequestParam(required = false, defaultValue = "date_desc") String orderBy,
                      @RequestParam(required = false, defaultValue = "0") int page,
                      @RequestParam(required = false, defaultValue = "10") int size,
                      Model model) {
        
        // Convertir les chaînes vides en null pour les dates
        if (dateDebut != null && dateDebut.trim().isEmpty()) {
            dateDebut = null;
        }
        if (dateFin != null && dateFin.trim().isEmpty()) {
            dateFin = null;
        }
        
        // Créer le Pageable
        Pageable pageable = PageRequest.of(page, size);
        
        Page<BonCommande> commandesPage = bonCommandeService.findWithFilters(fournisseurId, dateDebut, dateFin, statut, orderBy, pageable);
        model.addAttribute("commandes", commandesPage.getContent());
        model.addAttribute("page", commandesPage);
        
        // Données pour les dropdowns de filtres
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        
        // Valeurs des filtres pour pré-remplir le formulaire
        model.addAttribute("filterFournisseurId", fournisseurId);
        model.addAttribute("filterDateDebut", dateDebut);
        model.addAttribute("filterDateFin", dateFin);
        model.addAttribute("filterStatut", statut);
        model.addAttribute("orderBy", orderBy);
        model.addAttribute("size", size);
        
        return "bons-commande/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("commande", new BonCommande());
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        model.addAttribute("demandes", demandeAchatService.findByStatut(2)); // Demandes validées
        return "bons-commande/form";
    }

    @GetMapping("/recommander-fournisseur")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> recommanderFournisseur(@RequestParam Long demandeId) {
        Map<String, Object> meilleur = bonCommandeService.getMeilleurFournisseur(
            demandeId, 
            fournisseurService.findAll()
        );
        
        if (meilleur == null || meilleur.containsKey("error")) {
            Map<String, Object> error = new HashMap<>();
            String errorMessage = meilleur != null && meilleur.containsKey("error") ? 
                (String) meilleur.get("error") : 
                "Aucun fournisseur avec prix disponible";
            error.put("error", errorMessage);
            return ResponseEntity.ok(error);
        }
        
        Fournisseur f = (Fournisseur) meilleur.get("fournisseur");
        BigDecimal montant = (BigDecimal) meilleur.get("montant");
        Integer nbFournisseurs = (Integer) meilleur.get("nbFournisseursComplets");
        
        Map<String, Object> result = new HashMap<>();
        result.put("fournisseurId", f.getId());
        result.put("fournisseurNom", f.getLibelle());
        result.put("montant", montant);
        result.put("nbFournisseursComplets", nbFournisseurs);
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/verifier-fournisseur")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> verifierFournisseur(@RequestParam Long demandeId, @RequestParam Long fournisseurId) {
        try {
            Map<String, Object> verification = bonCommandeService.verifierFournisseurComplet(demandeId, fournisseurId);
            return ResponseEntity.ok(verification);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("complet", false);
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        BonCommande commande = bonCommandeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));
        model.addAttribute("commande", commande);
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        model.addAttribute("demandes", demandeAchatService.findByStatut(2));
        return "bons-commande/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute BonCommande commande, 
                       @RequestParam(name = "fournisseur.id", required = false) Long fournisseurId,
                       @RequestParam(name = "demandeAchat.id", required = false) Long demandeAchatId,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        if (fournisseurId != null) {
            fournisseurService.findById(fournisseurId).ifPresent(commande::setFournisseur);
        }
        if (demandeAchatId != null) {
            demandeAchatService.findById(demandeAchatId).ifPresent(commande::setDemandeAchat);
        }
        Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        if (commande.getId() == null) {
            // Création : initialiser tous les champs
            commande.setUtilisateur(utilisateur);
            commande.setStatut(0); // Brouillon
            commande.setDateCreation(java.time.LocalDate.now());
        } else {
            // Mise à jour : conserver les champs existants
            BonCommande existing = bonCommandeService.findById(commande.getId())
                    .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));
            commande.setUtilisateur(existing.getUtilisateur());
            commande.setStatut(existing.getStatut());
            commande.setDateCreation(existing.getDateCreation());
            commande.setHistoriques(existing.getHistoriques());
            commande.setBonReceptions(existing.getBonReceptions());
        }
        
        // Calculer automatiquement le montant en fonction de la demande et du fournisseur
        if (commande.getDemandeAchat() != null && commande.getFournisseur() != null) {
            BigDecimal montantCalcule = bonCommandeService.calculerMontantTotal(
                commande.getDemandeAchat().getId(),
                commande.getFournisseur().getId()
            );
            commande.setMontant(montantCalcule);
        }
        
        bonCommandeService.save(commande);
        redirectAttributes.addFlashAttribute("success", "Bon de commande enregistré avec succès");
        return "redirect:/bons-commande";
    }

    @GetMapping("/{id}")
    public String redirectToView(@PathVariable Long id) {
        return "redirect:/bons-commande/view/" + id;
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model, Authentication authentication) {
        BonCommande commande = bonCommandeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));
        model.addAttribute("commande", commande);
        Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("currentUser", utilisateur);
        
        // Vérifier si le bon de commande a déjà une facture payée
        boolean hasFacturePaye = factureFournisseurRepository.findByBonCommandeId(id).stream()
                .anyMatch(facture -> facture.getMouvementCaisse() != null);
        model.addAttribute("hasFacturePaye", hasFacturePaye);
        
        return "bons-commande/view";
    }

    @GetMapping("/envoyer/{id}")
    public String envoyer(@PathVariable Long id, Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            bonCommandeService.soumettre(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de commande envoyé");
            return "redirect:/bons-commande";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bons-commande/edit/" + id;
        }
    }

    @GetMapping("/confirmer/{id}")
    public String confirmer(@PathVariable Long id, Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            bonCommandeService.valider(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de commande confirmé");
            return "redirect:/bons-commande";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bons-commande/view/" + id;
        }
    }

    @GetMapping("/create-reception/{id}")
    public String createReception(@PathVariable Long id, Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            BonCommande commande = bonCommandeService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

            // Handle BC correctif separately
            if (commande.isCorrectif() || commande.getBonCommandeParent() != null) {
                bonReceptionService.createReceptionFromParentBonReception(commande, utilisateur);
            } else {
                // Handle normal BC
                // Ensure demande lines loaded
                if (commande.getDemandeAchat() != null) {
                    demandeAchatService.findByIdWithLignes(commande.getDemandeAchat().getId())
                            .ifPresent(commande::setDemandeAchat);
                }
                bonReceptionService.createFromBonCommande(commande, utilisateur);
            }
            
            redirectAttributes.addFlashAttribute("success", "Bon de réception créé");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bons-commande/view/" + id;
    }

    
    @PostMapping("/soumettre/{id}")
    public String soumettre(@PathVariable Long id, Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            bonCommandeService.soumettre(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de commande soumis pour validation");
            return "redirect:/bons-commande";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bons-commande/edit/" + id;
        }
    }

    @PostMapping("/valider/{id}")
    public String valider(@PathVariable Long id, Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            bonCommandeService.valider(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de commande validé");
            return "redirect:/bons-commande";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bons-commande/view/" + id;
        }
    }

    @PostMapping("/rejeter/{id}")
    public String rejeter(@PathVariable Long id, Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            bonCommandeService.rejeter(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de commande rejeté");
            return "redirect:/bons-commande";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bons-commande/view/" + id;
        }
    }

    @GetMapping("/a-valider")
    public String aValider(Model model) {
        model.addAttribute("commandes", bonCommandeService.findByStatut(1)); // En attente
        return "bons-commande/a-valider";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bonCommandeService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Bon de commande supprimé");
        return "redirect:/bons-commande";
    }

    @GetMapping("/calculer-montant")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> calculerMontant(
            @RequestParam Long demandeId,
            @RequestParam Long fournisseurId) {
        try {
            BigDecimal montant = bonCommandeService.calculerMontantTotal(demandeId, fournisseurId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("montant", montant);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("montant", 0);
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        BonCommande commande = bonCommandeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        if (commande.getStatut() == null || commande.getStatut() < 2) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        // Ensure demande lines are loaded to avoid lazy loading issues
        if (commande.getDemandeAchat() != null) {
            demandeAchatService.findByIdWithLignes(commande.getDemandeAchat().getId())
                .ifPresent(commande::setDemandeAchat);
        }

        ByteArrayInputStream bis = pdfService.generateBonCommandePdf(commande);
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[4096];
            int nRead;
            while ((nRead = bis.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] bytes = buffer.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bon-commande-" + id + ".pdf");
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lecture PDF: " + e.getMessage(), e);
        }
    }
}
