package com.gestion.controller;

import com.gestion.dto.DevisDto;
import com.gestion.entity.FactureProforma;
import com.gestion.entity.Produit;
import com.gestion.service.DevisService;
import com.gestion.service.PdfService;
import com.gestion.service.ProduitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/devis")
@RequiredArgsConstructor
public class DevisController {

    private final DevisService devisService;
    private final ProduitService produitService;
    private final PdfService pdfService;

    @GetMapping
    public ResponseEntity<List<DevisDto>> getAllDevis() {
        List<FactureProforma> devis = devisService.findAll();
        List<DevisDto> dtos = devis.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DevisDto> getDevisById(@PathVariable Long id) {
        Optional<FactureProforma> devis = devisService.findById(id);
        if (devis.isPresent()) {
            return ResponseEntity.ok(convertToDto(devis.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<DevisDto> createDevis(@RequestBody DevisDto devisDto) {
        FactureProforma devis = convertToEntity(devisDto);
        FactureProforma saved = devisService.save(devis);
        return ResponseEntity.ok(convertToDto(saved));
    }

    @PostMapping("/{id}/ligne")
    public ResponseEntity<DevisDto> ajouterLigne(
            @PathVariable Long id,
            @RequestParam Long produitId,
            @RequestParam Integer quantite,
            @RequestParam BigDecimal prixUnitaire) {

        Optional<Produit> produit = produitService.findById(produitId);
        if (produit.isPresent()) {
            FactureProforma devis = devisService.ajouterLigneDevis(id, produit.get(), quantite, prixUnitaire);
            return ResponseEntity.ok(convertToDto(devis));
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/{id}/remise")
    public ResponseEntity<DevisDto> appliquerRemise(
            @PathVariable Long id,
            @RequestParam BigDecimal pourcentage) {

        FactureProforma devis = devisService.calculerRemise(id, pourcentage);
        return ResponseEntity.ok(convertToDto(devis));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DevisDto> updateDevis(@PathVariable Long id, @RequestBody DevisDto devisDto) {
        Optional<FactureProforma> existing = devisService.findById(id);
        if (existing.isPresent()) {
            FactureProforma devis = convertToEntity(devisDto);
            devis.setId(id);
            FactureProforma saved = devisService.save(devis);
            return ResponseEntity.ok(convertToDto(saved));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevis(@PathVariable Long id) {
        devisService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generateDevisPdf(@PathVariable Long id) {
        Optional<FactureProforma> devis = devisService.findById(id);
        if (devis.isPresent()) {
            var bis = pdfService.generateDevisPdf(devis.get());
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
                return ResponseEntity.ok().headers(headers).body(bytes);
            } catch (java.io.IOException e) {
                throw new RuntimeException("Erreur lecture PDF: " + e.getMessage(), e);
            }
        }
        return ResponseEntity.notFound().build();
    }

    private DevisDto convertToDto(FactureProforma devis) {
        return DevisDto.builder()
                .id(devis.getId())
                .dateCreation(devis.getDateCreation())
                .nomClient(devis.getNomClient())
                .clientId(devis.getClient() != null ? devis.getClient().getId() : null)
                .clientNom(devis.getClient() != null ? devis.getClient().getNom() + " " + devis.getClient().getPrenom() : null)
                .utilisateurId(devis.getUtilisateur() != null ? devis.getUtilisateur().getId() : null)
                .utilisateurNom(devis.getUtilisateur() != null ? devis.getUtilisateur().getNom() : null)
                .lignes(devis.getLignes() != null ? devis.getLignes().stream()
                        .map(l -> DevisDto.DevisLigneDto.builder()
                                .id(l.getId())
                                .produitId(l.getProduit() != null ? l.getProduit().getId() : null)
                                .produitLibelle(l.getProduit() != null ? l.getProduit().getLibelle() : null)
                                .quantite(l.getQuantite())
                                .prixUnitaire(l.getPrixUnitaire())
                                .montantLigne(l.getMontantLigne())
                                .build())
                        .collect(Collectors.toList()) : null)
                .montantTotal(devis.getMontantTotal())
                .statut("Brouillon") // À implémenter selon les besoins
                .build();
    }

    private FactureProforma convertToEntity(DevisDto dto) {
        // Cette méthode nécessiterait de récupérer les entités Client et Utilisateur
        // Pour l'instant, on ne l'implémente que partiellement
        return FactureProforma.builder()
                .id(dto.getId())
                .dateCreation(dto.getDateCreation())
                .nomClient(dto.getNomClient())
                .build();
    }
}