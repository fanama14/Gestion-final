package com.gestion.controller;

import com.gestion.dto.PaiementDto;
import com.gestion.entity.FacturePayement;
import com.gestion.entity.FactureProforma;
import com.gestion.service.FacturePayementService;
import com.gestion.service.DevisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final FacturePayementService paiementService;
    private final DevisService devisService;

    @GetMapping
    public ResponseEntity<List<PaiementDto>> getAllPaiements() {
        List<FacturePayement> paiements = paiementService.findAll();
        List<PaiementDto> dtos = paiements.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaiementDto> getPaiementById(@PathVariable Long id) {
        Optional<FacturePayement> paiement = paiementService.findById(id);
        if (paiement.isPresent()) {
            return ResponseEntity.ok(convertToDto(paiement.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/facture/{factureId}")
    public ResponseEntity<List<PaiementDto>> getPaiementsByFacture(@PathVariable Long factureId) {
        List<FacturePayement> paiements = paiementService.findByFactureProforma(factureId);
        List<PaiementDto> dtos = paiements.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/facture/{factureId}")
    public ResponseEntity<PaiementDto> enregistrerPaiement(
            @PathVariable Long factureId,
            @RequestParam Double montant) {

        Optional<FactureProforma> facture = devisService.findById(factureId);
        if (facture.isPresent()) {
            FacturePayement paiement = paiementService.enregistrerPaiement(facture.get(), montant);
            return ResponseEntity.ok(convertToDto(paiement));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/valider")
    public ResponseEntity<PaiementDto> validerPaiement(@PathVariable Long id) {
        FacturePayement paiement = paiementService.validerPaiement(id);
        return ResponseEntity.ok(convertToDto(paiement));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaiementDto> updatePaiement(@PathVariable Long id, @RequestBody PaiementDto dto) {
        Optional<FacturePayement> existing = paiementService.findById(id);
        if (existing.isPresent()) {
            FacturePayement paiement = existing.get();
            paiement.setStatut(dto.getStatut());
            FacturePayement saved = paiementService.save(paiement);
            return ResponseEntity.ok(convertToDto(saved));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaiement(@PathVariable Long id) {
        paiementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private PaiementDto convertToDto(FacturePayement paiement) {
        return PaiementDto.builder()
                .id(paiement.getId())
                .dateCreation(paiement.getDateCreation())
                .statut(paiement.getStatut())
                .statutLibelle(getStatutLibelle(paiement.getStatut()))
                .factureProformaId(paiement.getFactureProforma() != null ? paiement.getFactureProforma().getId() : null)
                .mouvementCaisseId(paiement.getMouvementCaisse() != null ? paiement.getMouvementCaisse().getId() : null)
                .montant(paiement.getMouvementCaisse() != null ? paiement.getMouvementCaisse().getMontant() : null)
                .modePaiement("Espèces") // À implémenter selon les détails de paiement
                .build();
    }

    private String getStatutLibelle(Integer statut) {
        return switch (statut) {
            case 0 -> "En attente";
            case 1 -> "Validé";
            case 2 -> "Rejeté";
            default -> "Inconnu";
        };
    }
}