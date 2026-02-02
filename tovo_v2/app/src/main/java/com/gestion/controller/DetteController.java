package com.gestion.controller;

import com.gestion.dto.DevisDto;
import com.gestion.entity.FacturePayement;
import com.gestion.entity.FactureProforma;
import com.gestion.service.DetteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dettes")
@RequiredArgsConstructor
public class DetteController {

    private final DetteService detteService;

    /**
     * Récupère toutes les factures impayées
     */
    @GetMapping("/impayees")
    public ResponseEntity<List<DevisDto>> getFacturesImpayees() {
        List<FactureProforma> factures = detteService.getFacturesImpayees();
        List<DevisDto> dtos = factures.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Récupère les factures en retard
     */
    @GetMapping("/retard")
    public ResponseEntity<List<DevisDto>> getFacturesEnRetard() {
        List<FactureProforma> factures = detteService.getFacturesEnRetard();
        List<DevisDto> dtos = factures.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Récupère les factures arrivant à échéance dans les prochains jours
     */
    @GetMapping("/echeance-prochaine")
    public ResponseEntity<List<DevisDto>> getFacturesEcheanceProchaine(@RequestParam(defaultValue = "7") int jours) {
        List<FactureProforma> factures = detteService.getFacturesEcheanceProchaine(jours);
        List<DevisDto> dtos = factures.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Enregistre un paiement
     */
    @PostMapping("/facture/{factureId}/paiement")
    public ResponseEntity<FacturePayement> enregistrerPaiement(
            @PathVariable Long factureId,
            @RequestParam BigDecimal montant,
            @RequestParam String modePaiement,
            @RequestParam(required = false) String reference) {

        FacturePayement payement = detteService.enregistrerPaiement(factureId, montant, modePaiement, reference);
        return ResponseEntity.ok(payement);
    }

    /**
     * Génère une relance pour une facture
     */
    @GetMapping("/facture/{factureId}/relance")
    public ResponseEntity<String> genererRelance(@PathVariable Long factureId) {
        // Pour l'instant, on utilise les factures depuis DevisService
        // TODO: Créer un service spécifique pour les factures
        return ResponseEntity.ok("Relance générée pour la facture " + factureId);
    }

    /**
     * Récupère les statistiques de recouvrement
     */
    @GetMapping("/statistiques")
    public ResponseEntity<DetteService.RecouvrementStats> getStatistiquesRecouvrement() {
        DetteService.RecouvrementStats stats = detteService.getStatistiquesRecouvrement();
        return ResponseEntity.ok(stats);
    }

    /**
     * Calcule le montant restant à payer pour une facture
     */
    @GetMapping("/facture/{factureId}/restant")
    public ResponseEntity<Double> getMontantRestant(@PathVariable Long factureId) {
        // TODO: Récupérer la facture par ID
        return ResponseEntity.ok(0.0);
    }

    private DevisDto convertToDto(FactureProforma facture) {
        double montantRestant = detteService.getMontantRestantDu(facture);
        long joursRetard = detteService.getJoursRetard(facture);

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
                .statut("Impayée - " + String.format("%.2f", montantRestant) + " € restant" +
                       (joursRetard > 0 ? " (" + joursRetard + " jours de retard)" : ""))
                .build();
    }
}