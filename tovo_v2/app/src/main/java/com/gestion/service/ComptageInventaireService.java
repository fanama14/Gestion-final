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
public class ComptageInventaireService {

    private final ComptageInventaireRepository comptageRepository;
    private final EcartInventaireRepository ecartRepository;
    private final StatutEcartRepository statutEcartRepository;
    private final StatutAjustementRepository statutAjustementRepository;
    private final AjustementStockRepository ajustementRepository;

    public List<ComptageInventaire> findAll() {
        return comptageRepository.findAll();
    }

    public List<ComptageInventaire> findByCampagneId(Long campagneId) {
        return comptageRepository.findByCampagneId(campagneId);
    }

    public Optional<ComptageInventaire> findById(Long id) {
        return comptageRepository.findById(id);
    }

    @Transactional
    public ComptageInventaire enregistrerComptage(Long comptageId, Integer quantiteReelle, Utilisateur utilisateur) {
        ComptageInventaire comptage = comptageRepository.findById(comptageId)
                .orElseThrow(() -> new RuntimeException("Comptage non trouvé"));

        // Vérifier que la campagne est ouverte
        if (!"OUVERT".equals(comptage.getCampagne().getStatut().getLibelle())) {
            throw new IllegalStateException("La campagne n'est pas ouverte");
        }

        // Vérifier que le comptage n'a pas déjà été effectué (traçabilité)
        if (comptage.getQuantiteReelle() != null) {
            throw new IllegalStateException("Ce comptage a déjà été effectué et ne peut pas être modifié");
        }

        comptage.setQuantiteReelle(quantiteReelle);
        comptage.setDateSaisie(LocalDate.now());
        comptage.setUtilisateur(utilisateur);

        comptage = comptageRepository.save(comptage);

        // Créer automatiquement l'écart
        creerEcart(comptage, utilisateur);

        return comptage;
    }

    private void creerEcart(ComptageInventaire comptage, Utilisateur utilisateur) {
        int ecartValue = comptage.getQuantiteReelle() - comptage.getQuantiteSysteme();
        
        StatutEcart statutDetecte = statutEcartRepository.findByLibelle("DETECTE")
                .orElseThrow(() -> new RuntimeException("Statut DETECTE non trouvé"));

        // Calculer la valeur de l'écart
        BigDecimal prixUnitaire = comptage.getStock().getProduit().getPrix();
        BigDecimal valeurEcart = prixUnitaire != null 
                ? prixUnitaire.multiply(BigDecimal.valueOf(ecartValue))
                : BigDecimal.ZERO;

        EcartInventaire ecart = EcartInventaire.builder()
                .comptage(comptage)
                .ecart(ecartValue)
                .valeurEcart(valeurEcart)
                .dateDetection(LocalDate.now())
                .statut(statutDetecte)
                .build();

        ecart = ecartRepository.save(ecart);

        // Si écart != 0, créer automatiquement une proposition d'ajustement
        if (ecartValue != 0) {
            creerPropositionAjustement(ecart, utilisateur);
        }
    }

    private void creerPropositionAjustement(EcartInventaire ecart, Utilisateur utilisateur) {
        StatutAjustement statutPropose = statutAjustementRepository.findByLibelle("PROPOSE")
                .orElseThrow(() -> new RuntimeException("Statut PROPOSE non trouvé"));

        ComptageInventaire comptage = ecart.getComptage();

        AjustementStock ajustement = AjustementStock.builder()
                .ecart(ecart)
                .ancienneQuantite(comptage.getQuantiteSysteme())
                .nouvelleQuantite(comptage.getQuantiteReelle())
                .raison("Écart inventaire campagne #" + comptage.getCampagne().getId())
                .dateProposition(LocalDate.now())
                .statut(statutPropose)
                .proposePar(utilisateur)
                .build();

        ajustementRepository.save(ajustement);
    }

    public List<ComptageInventaire> findComptagesNonEffectues(Long campagneId) {
        return comptageRepository.findByCampagneId(campagneId).stream()
                .filter(c -> c.getQuantiteReelle() == null)
                .toList();
    }

    public List<ComptageInventaire> findComptagesEffectues(Long campagneId) {
        return comptageRepository.findByCampagneId(campagneId).stream()
                .filter(c -> c.getQuantiteReelle() != null)
                .toList();
    }
}
