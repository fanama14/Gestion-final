package com.gestion.controller;

import com.gestion.entity.FacturePayement;
import com.gestion.entity.FactureProforma;
import com.gestion.service.FacturePayementService;
import com.gestion.service.DevisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementMvcController {

    private final FacturePayementService paiementService;
    private final DevisService devisService;

    @GetMapping
    public String listPaiements(Model model) {
        List<FacturePayement> paiements = paiementService.findAll();
        model.addAttribute("paiements", paiements);
        return "paiements/list";
    }

    @GetMapping("/{id}")
    public String viewPaiement(@PathVariable Long id, Model model) {
        Optional<FacturePayement> paiement = paiementService.findById(id);
        if (paiement.isPresent()) {
            model.addAttribute("paiement", paiement.get());
            return "paiements/view";
        }
        return "redirect:/paiements";
    }

    @GetMapping("/facture/{factureId}")
    public String paiementsByFacture(@PathVariable Long factureId, Model model) {
        List<FacturePayement> paiements = paiementService.findByFactureProforma(factureId);
        Optional<FactureProforma> facture = devisService.findById(factureId);

        model.addAttribute("paiements", paiements);
        model.addAttribute("facture", facture.orElse(null));
        return "paiements/list";
    }

    @GetMapping("/nouveau/{factureId}")
    public String nouveauPaiement(@PathVariable Long factureId, Model model) {
        Optional<FactureProforma> facture = devisService.findById(factureId);
        if (facture.isPresent()) {
            model.addAttribute("facture", facture.get());
            return "paiements/form";
        }
        return "redirect:/facturation/factures";
    }

    @PostMapping
    public String enregistrerPaiement(@RequestParam Long factureId,
                                    @RequestParam Double montant,
                                    RedirectAttributes redirectAttributes) {
        try {
            Optional<FactureProforma> facture = devisService.findById(factureId);
            if (facture.isPresent()) {
                FacturePayement paiement = paiementService.enregistrerPaiement(facture.get(), montant);
                redirectAttributes.addFlashAttribute("success", "Paiement enregistré avec succès");
                return "redirect:/paiements/" + paiement.getId();
            } else {
                redirectAttributes.addFlashAttribute("error", "Facture non trouvée");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'enregistrement: " + e.getMessage());
        }
        return "redirect:/facturation/factures";
    }

    @PostMapping("/{id}/valider")
    public String validerPaiement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            FacturePayement paiement = paiementService.validerPaiement(id);
            redirectAttributes.addFlashAttribute("success", "Paiement validé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la validation: " + e.getMessage());
        }
        return "redirect:/paiements/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deletePaiement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            paiementService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Paiement supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression: " + e.getMessage());
        }
        return "redirect:/paiements";
    }
}