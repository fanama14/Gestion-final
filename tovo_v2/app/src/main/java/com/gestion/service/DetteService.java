package com.gestion.service;

import com.gestion.entity.FacturePayement;
import com.gestion.entity.FactureProforma;
import com.gestion.repository.FacturePayementRepository;
import com.gestion.repository.FactureProformaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DetteService {

    private final FactureProformaRepository factureRepository;
    private final FacturePayementRepository payementRepository;

    /**
     * Récupère toutes les factures impayées ou partiellement payées
     */
    public List<FactureProforma> getFacturesImpayees() {
        List<FactureProforma> factures = factureRepository.findAll();
        return factures.stream()
                .filter(f -> getMontantRestantDu(f) > 0)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les factures en retard (date d'échéance dépassée)
     */
    public List<FactureProforma> getFacturesEnRetard() {
        LocalDate today = LocalDate.now();
        return getFacturesImpayees().stream()
                .filter(f -> f.getDateEcheance() != null && f.getDateEcheance().isBefore(today))
                .collect(Collectors.toList());
    }

    /**
     * Récupère les factures arrivant à échéance dans les prochains jours
     */
    public List<FactureProforma> getFacturesEcheanceProchaine(int jours) {
        LocalDate limit = LocalDate.now().plusDays(jours);
        return getFacturesImpayees().stream()
                .filter(f -> f.getDateEcheance() != null &&
                           f.getDateEcheance().isAfter(LocalDate.now()) &&
                           f.getDateEcheance().isBefore(limit))
                .collect(Collectors.toList());
    }

    /**
     * Calcule le montant restant à payer pour une facture
     */
    public double getMontantRestantDu(FactureProforma facture) {
        if (facture.getMontantTotal() == null) return 0;

        BigDecimal totalPaye = payementRepository.findByFactureProformaId(facture.getId())
                .stream()
                .map(FacturePayement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return facture.getMontantTotal().subtract(totalPaye).doubleValue();
    }

    /**
     * Calcule le nombre de jours de retard pour une facture
     */
    public long getJoursRetard(FactureProforma facture) {
        if (facture.getDateEcheance() == null) return 0;

        LocalDate today = LocalDate.now();
        if (facture.getDateEcheance().isBefore(today)) {
            return java.time.temporal.ChronoUnit.DAYS.between(facture.getDateEcheance(), today);
        }
        return 0;
    }

    /**
     * Enregistre un paiement partiel ou total
     */
    @Transactional
    public FacturePayement enregistrerPaiement(Long factureId, BigDecimal montant, String modePaiement, String reference) {
        FactureProforma facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        FacturePayement payement = FacturePayement.builder()
                .factureProforma(facture)
                .montant(montant)
                .datePaiement(LocalDateTime.now())
                .modePaiement(modePaiement)
                .reference(reference)
                .build();

        return payementRepository.save(payement);
    }

    /**
     * Génère une relance pour une facture en retard
     */
    public String genererRelance(FactureProforma facture) {
        long joursRetard = getJoursRetard(facture);
        double montantRestant = getMontantRestantDu(facture);

        StringBuilder relance = new StringBuilder();
        relance.append("RELANCE DE PAIEMENT\n\n");
        relance.append("Facture N°: ").append(facture.getId()).append("\n");
        relance.append("Client: ").append(facture.getNomClient()).append("\n");
        relance.append("Date d'échéance: ").append(facture.getDateEcheance()).append("\n");
        relance.append("Jours de retard: ").append(joursRetard).append("\n");
        relance.append("Montant restant dû: ").append(String.format("%.2f", montantRestant)).append(" €\n\n");

        if (joursRetard <= 30) {
            relance.append("Première relance: Veuillez régulariser votre situation dans les plus brefs délais.");
        } else if (joursRetard <= 60) {
            relance.append("Deuxième relance: Des pénalités de retard seront appliquées si le paiement n'intervient pas rapidement.");
        } else {
            relance.append("Dernière relance: Des poursuites judiciaires seront engagées en cas de non-paiement.");
        }

        return relance.toString();
    }

    /**
     * Calcule les pénalités de retard (exemple: 1% par mois de retard)
     */
    public double calculerPenalitesRetard(FactureProforma facture) {
        long joursRetard = getJoursRetard(facture);
        if (joursRetard <= 0) return 0;

        double montantRestant = getMontantRestantDu(facture);
        double tauxPenalitesMensuel = 0.01; // 1% par mois
        int moisRetard = (int) Math.ceil(joursRetard / 30.0);

        return montantRestant * tauxPenalitesMensuel * moisRetard;
    }

    /**
     * Récupère les statistiques de recouvrement
     */
    public RecouvrementStats getStatistiquesRecouvrement() {
        List<FactureProforma> facturesImpayees = getFacturesImpayees();
        List<FactureProforma> facturesEnRetard = getFacturesEnRetard();

        double totalCreances = facturesImpayees.stream()
                .mapToDouble(this::getMontantRestantDu)
                .sum();

        double totalRetard = facturesEnRetard.stream()
                .mapToDouble(this::getMontantRestantDu)
                .sum();

        return RecouvrementStats.builder()
                .nombreFacturesImpayees(facturesImpayees.size())
                .nombreFacturesEnRetard(facturesEnRetard.size())
                .montantTotalCreances(totalCreances)
                .montantTotalRetard(totalRetard)
                .build();
    }

    /**
     * Classe pour les statistiques de recouvrement
     */
    @lombok.Data
    @lombok.Builder
    public static class RecouvrementStats {
        private int nombreFacturesImpayees;
        private int nombreFacturesEnRetard;
        private double montantTotalCreances;
        private double montantTotalRetard;
    }
}