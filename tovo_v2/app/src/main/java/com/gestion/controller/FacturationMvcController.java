package com.gestion.controller;

import com.gestion.entity.FactureProforma;
import com.gestion.entity.FacturePayement;
import com.gestion.service.FacturePayementService;
import com.gestion.service.PdfService;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import com.gestion.service.DevisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/facturation")
@RequiredArgsConstructor
public class FacturationMvcController {

    private final DevisService devisService;
    private final FacturePayementService facturePayementService;
    private final PdfService pdfService;

    @GetMapping("/factures")
    public String listFactures(Model model,
                               @RequestParam(required = false) String client,
                               @RequestParam(required = false) String dateFrom,
                               @RequestParam(required = false) String dateTo,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {

        List<FactureProforma> all = devisService.findAll();
        var stream = all.stream();

        if (client != null && !client.isEmpty()) {
            String lower = client.toLowerCase();
            stream = stream.filter(d -> d.getNomClient() != null && d.getNomClient().toLowerCase().contains(lower));
        }

        java.time.LocalDate from = null;
        java.time.LocalDate to = null;
        try {
            if (dateFrom != null && !dateFrom.isEmpty()) from = java.time.LocalDate.parse(dateFrom);
        } catch (Exception ignored) {}
        try {
            if (dateTo != null && !dateTo.isEmpty()) to = java.time.LocalDate.parse(dateTo);
        } catch (Exception ignored) {}

        if (from != null) {
            final java.time.LocalDate f = from;
            stream = stream.filter(d -> d.getDateCreation() != null && (d.getDateCreation().isEqual(f) || d.getDateCreation().isAfter(f)));
        }
        if (to != null) {
            final java.time.LocalDate t = to;
            stream = stream.filter(d -> d.getDateCreation() != null && (d.getDateCreation().isEqual(t) || d.getDateCreation().isBefore(t)));
        }

        List<FactureProforma> filtered = stream
                .sorted(java.util.Comparator.comparing(FactureProforma::getDateCreation).reversed())
                .collect(java.util.stream.Collectors.toList());

        int total = filtered.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<FactureProforma> pageList = new java.util.ArrayList<>();
        if (fromIndex < total) {
            pageList = filtered.subList(fromIndex, toIndex);
        }

        model.addAttribute("factures", pageList);
        // compute sum of paiements per facture for the current page
        Map<Long, BigDecimal> paiementsSums = new HashMap<>();
        for (FactureProforma f : pageList) {
            List<FacturePayement> ps = facturePayementService.findByFactureProforma(f.getId());
            BigDecimal sum = ps.stream()
                .map(p -> p.getMouvementCaisse() != null ? p.getMouvementCaisse().getMontant() : p.getMontant())
                .filter(m -> m != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            paiementsSums.put(f.getId(), sum);
        }
        model.addAttribute("paiementsSums", paiementsSums);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);
        model.addAttribute("filterClient", client);
        model.addAttribute("filterDateFrom", dateFrom);
        model.addAttribute("filterDateTo", dateTo);

        return "facturation/list";
    }

    @GetMapping("/facture/{id}")
    public String viewFacture(@PathVariable Long id, Model model) {
        Optional<FactureProforma> facture = devisService.findById(id);
        if (facture.isPresent()) {
            model.addAttribute("facture", facture.get());
            List<FacturePayement> paiements = facturePayementService.findByFactureProforma(id);
            model.addAttribute("paiements", paiements);
            return "facturation/view";
        }
        return "redirect:/facturation/factures";
    }

    @PostMapping("/generer/{devisId}")
    public String genererFacture(@PathVariable Long devisId, RedirectAttributes redirectAttributes) {
        try {
            Optional<FactureProforma> devis = devisService.findById(devisId);
            if (devis.isPresent()) {
                // Pour l'instant, la génération de facture consiste à marquer le devis comme accepté
                // TODO: Créer une entité Facture séparée si nécessaire
                redirectAttributes.addFlashAttribute("success", "Facture générée avec succès");
                return "redirect:/facturation/facture/" + devisId;
            } else {
                redirectAttributes.addFlashAttribute("error", "Devis non trouvé");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la génération: " + e.getMessage());
        }
        return "redirect:/devis";
    }

    @GetMapping("/facture/{id}/pdf")
    public ResponseEntity<byte[]> genererPdf(@PathVariable Long id) {
        Optional<FactureProforma> facture = devisService.findById(id);
        if (facture.isPresent()) {
            try {
                ByteArrayInputStream pdf = pdfService.generateDevisPdf(facture.get());
                byte[] pdfBytes = pdf.readAllBytes();
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("attachment", "facture-" + id + ".pdf");
                headers.setContentLength(pdfBytes.length);

                return ResponseEntity.ok()
                        .headers(headers)
                        .body(pdfBytes);
            } catch (Exception e) {
                throw new RuntimeException("Erreur lors de la génération du PDF: " + e.getMessage(), e);
            }
        }
        return ResponseEntity.notFound().build();
    }
}