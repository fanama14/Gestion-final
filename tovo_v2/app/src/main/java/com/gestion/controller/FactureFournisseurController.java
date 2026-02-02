package com.gestion.controller;

import com.gestion.entity.*;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/factures-fournisseur")
@RequiredArgsConstructor
public class FactureFournisseurController {

    private final FactureFournisseurService factureFournisseurService;
    private final BonCommandeService bonCommandeService;
    private final BonReceptionService bonReceptionService;
    private final UtilisateurService utilisateurService;
    private final CaisseService caisseService;
    private final com.gestion.service.PdfService pdfService;
    private final com.gestion.service.DemandeAchatService demandeAchatService;

    @GetMapping
    public String list(@RequestParam(required = false) String filter, Model model) {
        if (filter != null) {
            switch (filter) {
                case "attente" -> model.addAttribute("factures", 
                    factureFournisseurService.findAll().stream()
                        .filter(f -> f.getEstValide() == null).toList());
                case "conformes" -> model.addAttribute("factures", 
                    factureFournisseurService.findByEstValide(true));
                case "litiges" -> model.addAttribute("factures", 
                    factureFournisseurService.findByEstValide(false));
                default -> model.addAttribute("factures", factureFournisseurService.findAll());
            }
        } else {
            model.addAttribute("factures", factureFournisseurService.findAll());
        }
        
        model.addAttribute("countEnAttente", factureFournisseurService.countEnAttente());
        model.addAttribute("countConformes", factureFournisseurService.countConformes());
        model.addAttribute("countLitiges", factureFournisseurService.countEnLitige());
        
        return "factures-fournisseur/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long bonCommandeId, Model model) {
        FactureFournisseur facture = new FactureFournisseur();
        
        if (bonCommandeId != null) {
            bonCommandeService.findById(bonCommandeId).ifPresent(bc -> {
                facture.setBonCommande(bc);
                facture.setMontant(bc.getMontant()); // Pré-remplir avec le montant du BC
            });
        }
        
        model.addAttribute("facture", facture);
        model.addAttribute("bonCommandes", bonCommandeService.findByStatut(2)); // BCs validés
        return "factures-fournisseur/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        FactureFournisseur facture = factureFournisseurService.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));
        
        // Ne permettre la modification que si non validée
        if (facture.getEstValide() != null) {
            throw new RuntimeException("Une facture validée ne peut pas être modifiée");
        }
        
        model.addAttribute("facture", facture);
        model.addAttribute("bonCommandes", bonCommandeService.findByStatut(2));
        return "factures-fournisseur/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute FactureFournisseur facture,
                       RedirectAttributes redirectAttributes) {
        try {
            // Si un bonCommande est référencé (par ID), charger l'entité complète
            if (facture.getBonCommande() != null && facture.getBonCommande().getId() != null) {
                facture.setBonCommande(bonCommandeService.findById(facture.getBonCommande().getId())
                    .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé")));
            }
            
            factureFournisseurService.save(facture);
            redirectAttributes.addFlashAttribute("success", "Facture enregistrée avec succès");
            return "redirect:/factures-fournisseur";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur/new";
        }
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        FactureFournisseur facture = factureFournisseurService.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));
        
        // Récupérer l'historique des bons de réception liés au BC
        List<BonReception> receptions = bonReceptionService.findByBonCommande(facture.getBonCommande().getId());
        List<BonReceptionHistorique> historiques = new ArrayList<>();
        for (BonReception reception : receptions) {
            historiques.addAll(bonReceptionService.getHistorique(reception.getId()));
        }
        
        model.addAttribute("facture", facture);
        model.addAttribute("statut", getStatutLibelle(facture));
        model.addAttribute("receptions", receptions);
        model.addAttribute("historiques", historiques);
        return "factures-fournisseur/view";
    }

    @PostMapping("/valider-3way/{id}")
    public String valider3Way(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            FactureFournisseurService.ValidationResult result = 
                factureFournisseurService.validerFacture3WayMatch(id);
            
            if (result.isValide() && !result.isNecessiteDecision()) {
                redirectAttributes.addFlashAttribute("success", result.getMessage());
            } else if (result.isNecessiteDecision()) {
                redirectAttributes.addFlashAttribute("warning", result.getMessage());
                redirectAttributes.addFlashAttribute("ecartsReception", result.getEcartsReception());
            } else {
                redirectAttributes.addFlashAttribute("warning", result.getMessage());
                redirectAttributes.addFlashAttribute("problemes", result.getProblemes());
            }
            
            return "redirect:/factures-fournisseur/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur/view/" + id;
        }
    }

    @PostMapping("/signaler-litige/{id}")
    public String signalerLitige(@PathVariable Long id,
                                   @RequestParam(required = false) String motif,
                                   RedirectAttributes redirectAttributes) {
        try {
            factureFournisseurService.signalerLitige(id, motif);
            redirectAttributes.addFlashAttribute("warning", "Litige signalé - La facture est bloquée");
            return "redirect:/factures-fournisseur/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur/view/" + id;
        }
    }

    @PostMapping("/accepter-malgre-ecarts/{id}")
    public String accepterMalgreEcarts(@PathVariable Long id,
                                        @RequestParam(required = false) String justification,
                                        RedirectAttributes redirectAttributes) {
        try {
            factureFournisseurService.accepterMalgreEcarts(id, justification);
            redirectAttributes.addFlashAttribute("success", "Facture acceptée malgré les écarts");
            return "redirect:/factures-fournisseur/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur/view/" + id;
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            factureFournisseurService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Facture supprimée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression");
        }
        return "redirect:/factures-fournisseur";
    }

    /**
     * Affiche le formulaire de paiement d'une facture
     * Accessible uniquement aux ADMIN et RESPONSABLE_FINANCE
     */
    @GetMapping("/payer/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_FINANCE')")
    public String showPaymentForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            FactureFournisseur facture = factureFournisseurService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

            // Vérifier que la facture peut être payée
            if (!factureFournisseurService.peutEtrePayee(id)) {
                redirectAttributes.addFlashAttribute("error", "Cette facture ne peut pas être payée");
                return "redirect:/factures-fournisseur/view/" + id;
            }

            model.addAttribute("facture", facture);
            model.addAttribute("caisses", caisseService.findAllActives());
            return "factures-fournisseur/paiement";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur";
        }
    }

    /**
     * Effectue le paiement d'une facture
     * Crée automatiquement un mouvement de caisse (Décaissement)
     */
    @PostMapping("/payer/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RESPONSABLE_FINANCE')")
    public String payerFacture(@PathVariable Long id, 
                               @RequestParam Long caisseId,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Caisse caisse = caisseService.findById(caisseId)
                    .orElseThrow(() -> new RuntimeException("Caisse non trouvée"));

            MouvementCaisse mouvement = factureFournisseurService.payerFacture(id, caisse, utilisateur);
            
            redirectAttributes.addFlashAttribute("success", 
                String.format("Paiement effectué avec succès. Montant: %.2f Ar", mouvement.getMontant()));
            return "redirect:/factures-fournisseur/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur/payer/" + id;
        }
    }
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        FactureFournisseur facture = factureFournisseurService.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        // Ensure demande lines are loaded
        if (facture.getBonCommande() != null && facture.getBonCommande().getDemandeAchat() != null) {
            demandeAchatService.findByIdWithLignes(facture.getBonCommande().getDemandeAchat().getId())
                .ifPresent(d -> facture.getBonCommande().setDemandeAchat(d));
        }

        ByteArrayInputStream bis = pdfService.generateFactureFournisseurPdf(facture);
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
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=facture-fournisseur-" + id + ".pdf");
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lecture PDF: " + e.getMessage(), e);
        }
    }
    private String getStatutLibelle(FactureFournisseur facture) {
        // Si la facture a été payée, afficher "Payée"
        if (facture.getMouvementCaisse() != null) {
            return "Payée";
        }
        
        if (facture.getEstValide() == null) {
            return "En attente de validation";
        } else if (facture.getEstValide()) {
            return "Conforme (3-Way Match validé)";
        } else {
            return "En litige (Non conforme)";
        }
    }
}
