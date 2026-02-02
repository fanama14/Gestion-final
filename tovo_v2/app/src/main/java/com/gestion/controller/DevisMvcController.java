package com.gestion.controller;

import com.gestion.entity.Client;
import com.gestion.entity.FactureProforma;
import com.gestion.entity.DevisStatut;
import com.gestion.entity.FactureProformaFille;
import com.gestion.entity.Produit;
import com.gestion.entity.Utilisateur;
import com.gestion.entity.Utilisateur;
import com.gestion.service.ClientService;
import com.gestion.service.DevisService;
import com.gestion.service.ProduitService;
import com.gestion.repository.UtilisateurRepository;
import com.gestion.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/devis")
@RequiredArgsConstructor
public class DevisMvcController {

    private final DevisService devisService;
    private final ClientService clientService;
    private final ProduitService produitService;
    private final UtilisateurRepository utilisateurRepository;
    private final PdfService pdfService;

    @GetMapping
    public String listDevis(Model model,
                            @RequestParam(required = false) String client,
                            @RequestParam(required = false) String statut,
                            @RequestParam(required = false) String dateFrom,
                            @RequestParam(required = false) String dateTo,
                            @RequestParam(required = false) BigDecimal minAmount,
                            @RequestParam(required = false) BigDecimal maxAmount,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size) {

        List<FactureProforma> all = devisService.findAll();

        var stream = all.stream();

        if (client != null && !client.isEmpty()) {
            String c = client.toLowerCase();
            stream = stream.filter(d -> d.getNomClient() != null && d.getNomClient().toLowerCase().contains(c));
        }
        if (statut != null && !statut.isEmpty()) {
            String s = statut.toLowerCase();
            stream = stream.filter(d -> d.getStatut() != null && d.getStatut().name().toLowerCase().equals(s));
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            LocalDate df = LocalDate.parse(dateFrom);
            stream = stream.filter(d -> d.getDateCreation() != null && !d.getDateCreation().isBefore(df));
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            LocalDate dt = LocalDate.parse(dateTo);
            stream = stream.filter(d -> d.getDateCreation() != null && !d.getDateCreation().isAfter(dt));
        }
        if (minAmount != null) {
            stream = stream.filter(d -> d.getMontantTotal() != null && d.getMontantTotal().compareTo(minAmount) >= 0);
        }
        if (maxAmount != null) {
            stream = stream.filter(d -> d.getMontantTotal() != null && d.getMontantTotal().compareTo(maxAmount) <= 0);
        }

        List<FactureProforma> filtered = stream
                .sorted(Comparator.comparing(FactureProforma::getDateCreation).reversed())
                .collect(Collectors.toList());

        int total = filtered.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<FactureProforma> pageList = new ArrayList<>();
        if (fromIndex < total) {
            pageList = filtered.subList(fromIndex, toIndex);
        }

        List<Client> clients = clientService.findAll();
        List<Produit> produits = produitService.findAll();

        model.addAttribute("devisList", pageList);
        model.addAttribute("clients", clients);
        model.addAttribute("produits", produits);
        model.addAttribute("statuts", DevisStatut.values());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);
        model.addAttribute("filterClient", client);
        model.addAttribute("filterStatut", statut);
        model.addAttribute("filterDateFrom", dateFrom);
        model.addAttribute("filterDateTo", dateTo);
        model.addAttribute("filterMinAmount", minAmount);
        model.addAttribute("filterMaxAmount", maxAmount);

        return "devis/list";
    }

    @GetMapping("/nouveau")
    public String nouveauDevis(Model model) {
        FactureProforma devis = devisService.creerDevisBrouillon();
        List<Client> clients = clientService.findAll();
        List<Produit> produits = produitService.findAll();

        model.addAttribute("devis", devis);
        model.addAttribute("clients", clients);
        model.addAttribute("produits", produits);
        return "devis/form";
    }

    @GetMapping("/{id}/edit")
    public String editDevis(@PathVariable Long id, Model model) {
        Optional<FactureProforma> devis = devisService.findById(id);
        if (devis.isPresent()) {
            List<Client> clients = clientService.findAll();
            List<Produit> produits = produitService.findAll();

            model.addAttribute("devis", devis.get());
            model.addAttribute("clients", clients);
            model.addAttribute("produits", produits);
            return "devis/form";
        }
        return "redirect:/devis";
    }

    @GetMapping("/{id}")
    public String viewDevis(@PathVariable Long id, Model model) {
        Optional<FactureProforma> devis = devisService.findById(id);
        if (devis.isPresent()) {
            model.addAttribute("devis", devis.get());
            return "devis/view";
        }
        return "redirect:/devis";
    }

    @PostMapping
    public String saveDevis(@RequestParam String nomClient, @RequestParam(required = false) String dateCreation,
                            @RequestParam(required = false) List<Long> lignesProduitId, @RequestParam(required = false) List<Integer> lignesQuantite, @RequestParam(required = false) List<BigDecimal> lignesPrixUnitaire,
                            RedirectAttributes redirectAttributes) {
        try {
            FactureProforma devis = new FactureProforma();
            if (dateCreation != null && !dateCreation.isEmpty()) {
                devis.setDateCreation(LocalDate.parse(dateCreation));
            } else {
                devis.setDateCreation(LocalDate.now());
            }

            // Set the client based on nomClient
            if (nomClient != null && !nomClient.isEmpty()) {
                Client client = clientService.findByNomComplet(nomClient);
                if (client != null) {
                    devis.setClient(client);
                    devis.setNomClient(nomClient);
                } else {
                    throw new RuntimeException("Client non trouvé");
                }
            }

            // Set utilisateur from current user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                String email = authentication.getName();
                Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                devis.setUtilisateur(utilisateur);
            }

            // Validate lignes
            if (lignesProduitId == null || lignesProduitId.isEmpty()) {
                throw new RuntimeException("Au moins une ligne est requise");
            }
            if (lignesQuantite == null || lignesQuantite.size() != lignesProduitId.size() ||
                lignesPrixUnitaire == null || lignesPrixUnitaire.size() != lignesProduitId.size()) {
                throw new RuntimeException("Données des lignes incomplètes");
            }

            // Filter out incomplete lines (where any field is null)
            List<Long> filteredProduitId = new ArrayList<>();
            List<Integer> filteredQuantite = new ArrayList<>();
            List<BigDecimal> filteredPrixUnitaire = new ArrayList<>();
            for (int i = 0; i < lignesProduitId.size(); i++) {
                if (lignesProduitId.get(i) != null && lignesQuantite.get(i) != null && lignesPrixUnitaire.get(i) != null) {
                    filteredProduitId.add(lignesProduitId.get(i));
                    filteredQuantite.add(lignesQuantite.get(i));
                    filteredPrixUnitaire.add(lignesPrixUnitaire.get(i));
                }
            }
            if (filteredProduitId.isEmpty()) {
                throw new RuntimeException("Au moins une ligne complète est requise");
            }

            // Build lignes
            List<FactureProformaFille> lignes = new ArrayList<>();
            for (int i = 0; i < filteredProduitId.size(); i++) {
                final int lineNum = i + 1;
                Produit produit = produitService.findById(filteredProduitId.get(i)).orElseThrow(() -> new RuntimeException("Produit non trouvé pour la ligne " + lineNum));
                FactureProformaFille ligne = new FactureProformaFille();
                ligne.setProduit(produit);
                ligne.setQuantite(filteredQuantite.get(i));
                ligne.setPrixUnitaire(filteredPrixUnitaire.get(i));
                ligne.setFactureProforma(devis);
                lignes.add(ligne);
            }
            devis.setLignes(lignes);

            // set initial statut
            devis.setStatut(DevisStatut.BROUILLON);
            devis.setStatutDate(LocalDate.now());
            devisService.save(devis);
            redirectAttributes.addFlashAttribute("success", "Devis enregistré avec succès");
            return "redirect:/devis";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'enregistrement: " + e.getMessage());
            return "redirect:/devis/nouveau";
        }
    }

    @PostMapping("/{id}")
    public String updateDevis(@PathVariable Long id,
                             @RequestParam String nomClient,
                             @RequestParam(required = false) String dateCreation,
                             @RequestParam(required = false) List<Long> lignesProduitId,
                             @RequestParam(required = false) List<Integer> lignesQuantite,
                             @RequestParam(required = false) List<BigDecimal> lignesPrixUnitaire,
                             RedirectAttributes redirectAttributes) {
        try {
            Optional<FactureProforma> optional = devisService.findById(id);
            if (optional.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Devis introuvable");
                return "redirect:/devis";
            }
            FactureProforma devis = optional.get();

            // prevent edits when not BROUILLON
            if (devis.getStatut() != null && devis.getStatut() != DevisStatut.BROUILLON) {
                redirectAttributes.addFlashAttribute("error", "Impossible de modifier un devis validé ou refusé");
                return "redirect:/devis";
            }

            if (dateCreation != null && !dateCreation.isEmpty()) {
                devis.setDateCreation(LocalDate.parse(dateCreation));
            } else {
                devis.setDateCreation(LocalDate.now());
            }

            if (nomClient != null && !nomClient.isEmpty()) {
                Client client = clientService.findByNomComplet(nomClient);
                if (client != null) {
                    devis.setClient(client);
                    devis.setNomClient(nomClient);
                } else {
                    throw new RuntimeException("Client non trouvé");
                }
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                String email = authentication.getName();
                Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                devis.setUtilisateur(utilisateur);
            }

            // If no lines posted, clear lines and save
            if (lignesProduitId == null || lignesProduitId.isEmpty()) {
                devis.setLignes(new ArrayList<>());
                devisService.save(devis);
                redirectAttributes.addFlashAttribute("success", "Devis mis à jour (sans lignes)");
                return "redirect:/devis";
            }

            if (lignesQuantite == null || lignesQuantite.size() != lignesProduitId.size() ||
                lignesPrixUnitaire == null || lignesPrixUnitaire.size() != lignesProduitId.size()) {
                throw new RuntimeException("Données des lignes incomplètes");
            }

            List<Long> filteredProduitId = new ArrayList<>();
            List<Integer> filteredQuantite = new ArrayList<>();
            List<BigDecimal> filteredPrixUnitaire = new ArrayList<>();
            for (int i = 0; i < lignesProduitId.size(); i++) {
                if (lignesProduitId.get(i) != null && lignesQuantite.get(i) != null && lignesPrixUnitaire.get(i) != null) {
                    filteredProduitId.add(lignesProduitId.get(i));
                    filteredQuantite.add(lignesQuantite.get(i));
                    filteredPrixUnitaire.add(lignesPrixUnitaire.get(i));
                }
            }

            List<FactureProformaFille> lignes = new ArrayList<>();
            for (int i = 0; i < filteredProduitId.size(); i++) {
                final int lineNum = i + 1;
                Produit produit = produitService.findById(filteredProduitId.get(i)).orElseThrow(() -> new RuntimeException("Produit non trouvé pour la ligne " + lineNum));
                FactureProformaFille ligne = new FactureProformaFille();
                ligne.setProduit(produit);
                ligne.setQuantite(filteredQuantite.get(i));
                ligne.setPrixUnitaire(filteredPrixUnitaire.get(i));
                ligne.setFactureProforma(devis);
                lignes.add(ligne);
            }
            devis.setLignes(lignes);

            devisService.save(devis);
            redirectAttributes.addFlashAttribute("success", "Devis modifié avec succès");
            return "redirect:/devis";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la modification: " + e.getMessage());
            return "redirect:/devis/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/valider")
    public String validerDevis(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<FactureProforma> optional = devisService.findById(id);
        if (optional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Devis introuvable");
            return "redirect:/devis";
        }
        FactureProforma devis = optional.get();
        if (devis.getClient() == null || devis.getLignes() == null || devis.getLignes().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Devis incomplet : client ou lignes manquants");
            return "redirect:/devis/" + id;
        }
        devis.setStatut(DevisStatut.VALIDE);
        devis.setStatutDate(LocalDate.now());
        devisService.save(devis);
        redirectAttributes.addFlashAttribute("success", "Devis validé");
        return "redirect:/devis";
    }

    @PostMapping("/{id}/refuser")
    public String refuserDevis(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<FactureProforma> optional = devisService.findById(id);
        if (optional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Devis introuvable");
            return "redirect:/devis";
        }
        FactureProforma devis = optional.get();
        devis.setStatut(DevisStatut.REFUSE);
        devis.setStatutDate(LocalDate.now());
        devisService.save(devis);
        redirectAttributes.addFlashAttribute("success", "Devis refusé");
        return "redirect:/devis";
    }

    @PostMapping("/{id}/delete")
    public String deleteDevis(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            devisService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Devis supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression: " + e.getMessage());
        }
        return "redirect:/devis";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Long id) {
        Optional<FactureProforma> optional = devisService.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        FactureProforma devis = optional.get();

        // Generate PDF (service method is transactional/read-only)
        var bis = pdfService.generateDevisPdf(devis);
        try {
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] data = new byte[4096];
            int nRead;
            while ((nRead = bis.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] bytes = buffer.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=devis-" + id + ".pdf");
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Erreur lecture PDF: " + e.getMessage(), e);
        }
    }
}