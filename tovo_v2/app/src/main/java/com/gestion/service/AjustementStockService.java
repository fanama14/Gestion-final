package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AjustementStockService {

    private final AjustementStockRepository ajustementRepository;
    private final StatutAjustementRepository statutAjustementRepository;
    private final StatutEcartRepository statutEcartRepository;
    private final StockRepository stockRepository;
    private final MvtStockRepository mvtStockRepository;
    private final MvtStockTypeRepository mvtStockTypeRepository;
    private final EcartInventaireRepository ecartRepository;

    public List<AjustementStock> findAll() {
        return ajustementRepository.findAllByOrderByDatePropositionDesc();
    }

    public Optional<AjustementStock> findById(Long id) {
        return ajustementRepository.findById(id);
    }

    public List<AjustementStock> findAjustementsEnAttente() {
        return ajustementRepository.findAjustementsEnAttente();
    }

    public List<AjustementStock> findByStatut(String statutLibelle) {
        return ajustementRepository.findByStatutLibelle(statutLibelle);
    }

    public List<AjustementStock> findByCampagneId(Long campagneId) {
        return ajustementRepository.findByCampagneId(campagneId);
    }

    @Transactional
    public AjustementStock validerAjustement(Long ajustementId, String justification, Utilisateur validateur) {
        AjustementStock ajustement = ajustementRepository.findById(ajustementId)
                .orElseThrow(() -> new RuntimeException("Ajustement non trouvé"));

        // Vérifier séparation des tâches: proposePar ≠ valideePar
        if (ajustement.getProposePar().getId().equals(validateur.getId())) {
            throw new IllegalStateException("L'utilisateur qui propose ne peut pas valider (séparation des tâches)");
        }

        // Vérifier que l'ajustement est en attente
        if (!"PROPOSE".equals(ajustement.getStatut().getLibelle())) {
            throw new IllegalStateException("L'ajustement n'est pas en attente de validation");
        }

        StatutAjustement statutApprouve = statutAjustementRepository.findByLibelle("APPROUVE")
                .orElseThrow(() -> new RuntimeException("Statut APPROUVE non trouvé"));

        ajustement.setStatut(statutApprouve);
        ajustement.setDateValidation(LocalDate.now());
        ajustement.setValideePar(validateur);
        if (justification != null && !justification.isEmpty()) {
            ajustement.setJustification(justification);
        }

        ajustement = ajustementRepository.save(ajustement);

        // Appliquer l'ajustement au stock
        appliquerAjustementStock(ajustement, validateur);

        // Marquer l'écart comme RESOLU
        resoudreEcart(ajustement.getEcart());

        return ajustement;
    }

    private void appliquerAjustementStock(AjustementStock ajustement, Utilisateur utilisateur) {
        Stock stock = ajustement.getEcart().getComptage().getStock();
        
        // Mettre à jour la quantité du stock
        stock.setQuantite(ajustement.getNouvelleQuantite());
        stockRepository.save(stock);

        // Créer le mouvement de stock de type AJUSTEMENT
        MvtStockType typeAjustement = mvtStockTypeRepository.findByLibelle("Ajustement")
                .orElseThrow(() -> new RuntimeException("Type Ajustement non trouvé"));

        int quantiteMouvement = ajustement.getNouvelleQuantite() - ajustement.getAncienneQuantite();

        MvtStock mouvement = MvtStock.builder()
                .stock(stock)
                .mvtStockType(typeAjustement)
                .quantite(quantiteMouvement)
                .dateCreation(LocalDate.now())
                .utilisateur(utilisateur)
                .build();

        mvtStockRepository.save(mouvement);
    }

    private void resoudreEcart(EcartInventaire ecart) {
        StatutEcart statutResolu = statutEcartRepository.findByLibelle("RESOLU")
                .orElseThrow(() -> new RuntimeException("Statut RESOLU non trouvé"));

        ecart.setStatut(statutResolu);
        ecartRepository.save(ecart);
    }

    @Transactional
    public AjustementStock rejeterAjustement(Long ajustementId, String commentaire, Utilisateur validateur) {
        AjustementStock ajustement = ajustementRepository.findById(ajustementId)
                .orElseThrow(() -> new RuntimeException("Ajustement non trouvé"));

        // Vérifier séparation des tâches
        if (ajustement.getProposePar().getId().equals(validateur.getId())) {
            throw new IllegalStateException("L'utilisateur qui propose ne peut pas rejeter (séparation des tâches)");
        }

        // Vérifier que l'ajustement est en attente
        if (!"PROPOSE".equals(ajustement.getStatut().getLibelle())) {
            throw new IllegalStateException("L'ajustement n'est pas en attente de validation");
        }

        StatutAjustement statutRejete = statutAjustementRepository.findByLibelle("REJETÉ")
                .orElseThrow(() -> new RuntimeException("Statut REJETÉ non trouvé"));

        ajustement.setStatut(statutRejete);
        ajustement.setDateValidation(LocalDate.now());
        ajustement.setValideePar(validateur);
        ajustement.setCommentaireRejet(commentaire);

        return ajustementRepository.save(ajustement);
    }
}
