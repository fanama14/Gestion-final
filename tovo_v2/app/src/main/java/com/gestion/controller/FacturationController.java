package com.gestion.controller;

import com.gestion.dto.DevisDto;
import com.gestion.entity.FactureProforma;
import com.gestion.service.DevisService;
import com.gestion.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/facturation")
@RequiredArgsConstructor
public class FacturationController {

    private final DevisService devisService;
    private final PdfService pdfService;

    @GetMapping("/factures")
    public ResponseEntity<List<DevisDto>> getAllFactures() {
        // Pour l'instant, les factures sont basées sur les devis
        // À l'avenir, il faudrait une entité Facture séparée
        List<FactureProforma> factures = devisService.findAll();
        List<DevisDto> dtos = factures.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/facture/{id}")
    public ResponseEntity<DevisDto> getFactureById(@PathVariable Long id) {
        Optional<FactureProforma> facture = devisService.findById(id);
        if (facture.isPresent()) {
            return ResponseEntity.ok(convertToDto(facture.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/generer/{devisId}")
    public ResponseEntity<DevisDto> genererFacture(@PathVariable Long devisId) {
        // Pour l'instant, la génération de facture consiste à marquer le devis comme accepté
        Optional<FactureProforma> devis = devisService.findById(devisId);
        if (devis.isPresent()) {
            // Ici on pourrait ajouter un champ statut au devis pour indiquer qu'il est facturé
            return ResponseEntity.ok(convertToDto(devis.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/facture/{id}/pdf")
    public ResponseEntity<byte[]> genererPdf(@PathVariable Long id) {
        Optional<FactureProforma> facture = devisService.findById(id);
        if (facture.isPresent()) {
            // byte[] pdfBytes = pdfService.generateFacturePdf(facture.get());

            // HttpHeaders headers = new HttpHeaders();
            // headers.setContentType(MediaType.APPLICATION_PDF);
            // headers.setContentDispositionFormData("attachment", "facture-" + id + ".pdf");
            // headers.setContentLength(pdfBytes.length);

            // return ResponseEntity.ok()
            //         .headers(headers)
            //         .body(pdfBytes);
        }
        return ResponseEntity.notFound().build();
    }

    private DevisDto convertToDto(FactureProforma facture) {
        return DevisDto.builder()
                .id(facture.getId())
                .dateCreation(facture.getDateCreation())
                .nomClient(facture.getNomClient())
                .clientId(facture.getClient() != null ? facture.getClient().getId() : null)
                .clientNom(facture.getClient() != null ? facture.getClient().getNom() + " " + facture.getClient().getPrenom() : null)
                .utilisateurId(facture.getUtilisateur() != null ? facture.getUtilisateur().getId() : null)
                .utilisateurNom(facture.getUtilisateur() != null ? facture.getUtilisateur().getNom() : null)
                .lignes(facture.getLignes() != null ? facture.getLignes().stream()
                        .map(l -> DevisDto.DevisLigneDto.builder()
                                .id(l.getId())
                                .produitId(l.getProduit() != null ? l.getProduit().getId() : null)
                                .produitLibelle(l.getProduit() != null ? l.getProduit().getLibelle() : null)
                                .quantite(l.getQuantite())
                                .prixUnitaire(l.getPrixUnitaire())
                                .montantLigne(l.getMontantLigne())
                                .build())
                        .collect(Collectors.toList()) : null)
                .montantTotal(facture.getMontantTotal())
                .statut("Facturé") // Statut spécifique aux factures
                .build();
    }
}