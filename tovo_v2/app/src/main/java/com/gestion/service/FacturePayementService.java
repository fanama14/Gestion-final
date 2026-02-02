package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FacturePayementService {

    private final FacturePayementRepository facturePayementRepository;
    private final MouvementCaisseRepository mouvementCaisseRepository;
    private final TypeMouvementCaisseRepository typeMouvementCaisseRepository;
    private final CaisseRepository caisseRepository;

    public List<FacturePayement> findAll() {
        return facturePayementRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<FacturePayement> findById(Long id) {
        return facturePayementRepository.findById(id);
    }

    public List<FacturePayement> findByFactureProforma(Long factureProformaId) {
        return facturePayementRepository.findByFactureProformaId(factureProformaId);
    }

    public List<FacturePayement> findByStatut(Integer statut) {
        return facturePayementRepository.findByStatut(statut);
    }

    public FacturePayement save(FacturePayement payement) {
        if (payement.getId() == null) {
            payement.setDateCreation(LocalDate.now());
        }
        return facturePayementRepository.save(payement);
    }

    public FacturePayement enregistrerPaiement(FactureProforma facture, Double montant) {
        if (montant == null || montant <= 0.0) {
            throw new RuntimeException("Montant de paiement invalide");
        }

        // Vérifier que la somme des paiements existants + montant ne dépasse pas le montant de la facture
        List<FacturePayement> exists = facturePayementRepository.findByFactureProformaId(facture.getId());
        java.math.BigDecimal sumExist = exists.stream()
            .map(p -> p.getMouvementCaisse() != null ? p.getMouvementCaisse().getMontant() : p.getMontant())
            .filter(m -> m != null)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        java.math.BigDecimal newTotal = sumExist.add(java.math.BigDecimal.valueOf(montant));
        if (facture.getMontantTotal() != null && newTotal.compareTo(facture.getMontantTotal()) > 0) {
            throw new RuntimeException("La somme des paiements dépasse le montant de la facture");
        }

        // Create an Encaissement mouvement de caisse and link it to the payment to satisfy NOT NULL constraint
        TypeMouvementCaisse typeEncaissement = typeMouvementCaisseRepository.findById(1L)
            .orElseThrow(() -> new RuntimeException("Type de mouvement 'Encaissement' non trouvé"));

        Caisse caisse = caisseRepository.findByEstActifTrue().stream()
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Aucune caisse active trouvée"));

        MouvementCaisse mouvement = MouvementCaisse.builder()
            .montant(BigDecimal.valueOf(montant))
            .dateCreation(LocalDate.now())
            .typeMouvementCaisse(typeEncaissement)
            .caisse(caisse)
            .build();

        MouvementCaisse savedMvt = mouvementCaisseRepository.save(mouvement);

        FacturePayement payement = FacturePayement.builder()
            .factureProforma(facture)
            .statut(0) // En attente
            .dateCreation(LocalDate.now())
            .montant(BigDecimal.valueOf(montant))
            .mouvementCaisse(savedMvt)
            .build();

        return save(payement);
    }

    public FacturePayement validerPaiement(Long id) {
        Optional<FacturePayement> optional = findById(id);
        if (optional.isPresent()) {
            FacturePayement payement = optional.get();
            payement.setStatut(1); // Validé
            return save(payement);
        }
        throw new RuntimeException("Paiement non trouvé");
    }

    public void delete(Long id) {
        facturePayementRepository.deleteById(id);
    }

    public long count() {
        return facturePayementRepository.count();
    }
}