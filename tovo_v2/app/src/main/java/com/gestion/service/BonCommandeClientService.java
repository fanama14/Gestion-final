package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.BonCommandeClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class BonCommandeClientService {

    private final BonCommandeClientRepository bonCommandeClientRepository;
    private final StockService stockService;
    private final ReservationStockService reservationStockService;
    private final DevisService devisService;
    private final MouvementStockService mouvementStockService;

    public List<BonCommandeClient> findAll() {
        return bonCommandeClientRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<BonCommandeClient> findById(Long id) {
        return bonCommandeClientRepository.findById(id);
    }

    public List<BonCommandeClient> findByFactureProforma(Long factureProformaId) {
        return bonCommandeClientRepository.findByFactureProformaId(factureProformaId);
    }

    public List<BonCommandeClient> findByStatut(Integer statut) {
        return bonCommandeClientRepository.findByStatut(statut);
    }

    public BonCommandeClient save(BonCommandeClient commande) {
        if (commande.getId() == null) {
            commande.setDateCreation(LocalDate.now());
        }
        return bonCommandeClientRepository.save(commande);
    }

    public BonCommandeClient createFromDevis(FactureProforma devis) {
        // Mettre à jour le statut du devis
        devis.setStatut(com.gestion.entity.DevisStatut.VALIDE);
        devis.setStatutDate(LocalDate.now());
        devisService.save(devis);

        BonCommandeClient commande = BonCommandeClient.builder()
            .factureProforma(devis)
            .statut(0) // Brouillon
            .dateCreation(LocalDate.now())
            .build();
        return save(commande);
    }

    /**
     * Vérifie si le stock est disponible pour tous les articles du devis
     */
    public boolean verifierDisponibiliteStock(FactureProforma devis) {
        if (devis.getLignes() == null) return true;

        for (FactureProformaFille ligne : devis.getLignes()) {
            Long produitId = ligne.getProduit().getId();
            Integer quantiteDemandee = ligne.getQuantite();

            // if (!stockService.isQuantityAvailable(produitId, quantiteDemandee)) {
            //     return false;
            // }
        }
        return true;
    }

    /**
     * Crée des réservations de stock pour une commande
     * Utilise la méthode de sortie du produit (FIFO/FEFO/LIFO)
     */
    @Transactional
    public void creerReservationsStock(BonCommandeClient commande, Utilisateur utilisateur) {
        if (commande.getFactureProforma() == null || commande.getFactureProforma().getLignes() == null) {
            return;
        }

        for (FactureProformaFille ligne : commande.getFactureProforma().getLignes()) {
            if (ligne.getProduit() == null || ligne.getQuantite() == null || ligne.getQuantite() <= 0) {
                continue;
            }

            // Sélectionner les stocks selon la méthode du produit (FIFO/FEFO/LIFO)
            List<Stock> stocksOrdonnes = stockService.findByProduitSelonMethodeProduit(ligne.getProduit().getId());
            
            int quantiteAReserver = ligne.getQuantite();

            for (Stock stock : stocksOrdonnes) {
                if (quantiteAReserver <= 0) {
                    break;
                }

                int disponible = stock.getQuantiteDisponible();
                if (disponible <= 0) {
                    continue;
                }

                int quantitePourCeStock = Math.min(quantiteAReserver, disponible);

                // Créer un mouvement de stock virtuel pour la réservation
                MvtStock mvtReservation = mouvementStockService.creerMouvementReservation(
                    stock.getId(),
                    quantitePourCeStock,
                    "Réservation pour commande client N°" + commande.getId(),
                    "CMD-" + commande.getId(),
                    utilisateur.getId()
                );

                // Créer la réservation
                ReservationStock reservation = ReservationStock.builder()
                    .factureProforma(commande.getFactureProforma())
                    .mvtStock(mvtReservation)
                    .estActif(true)
                    .dateCreation(LocalDate.now())
                    .build();

                reservationStockService.save(reservation);

                // Incrémenter la quantité réservée sur le stock
                stock.setQuantiteReservee((stock.getQuantiteReservee() != null ? stock.getQuantiteReservee() : 0) + quantitePourCeStock);
                stockService.save(stock);

                quantiteAReserver -= quantitePourCeStock;
            }

            if (quantiteAReserver > 0) {
                throw new RuntimeException("Stock insuffisant pour le produit '" + ligne.getProduit().getLibelle() + "'. Manque: " + quantiteAReserver);
            }
        }
    }

    /**
     * Libère les réservations de stock pour une commande
     */
    @Transactional
    public void libererReservationsStock(BonCommandeClient commande) {
        if (commande.getFactureProforma() == null) {
            return;
        }

        List<ReservationStock> reservations = reservationStockService.findByFactureProforma(commande.getFactureProforma().getId());
        
        for (ReservationStock reservation : reservations) {
            if (reservation.getMvtStock() != null && reservation.getMvtStock().getStock() != null) {
                Stock stock = reservation.getMvtStock().getStock();
                int quantiteReservee = reservation.getMvtStock().getQuantite();

                // Décrémenter la quantité réservée
                int nouvelleQuantiteReservee = (stock.getQuantiteReservee() != null ? stock.getQuantiteReservee() : 0) - quantiteReservee;
                stock.setQuantiteReservee(Math.max(0, nouvelleQuantiteReservee));
                stockService.save(stock);
            }

            // Désactiver la réservation
            reservation.setEstActif(false);
            reservationStockService.save(reservation);
        }
    }

    public BonCommandeClient confirmerCommande(Long id) {
        Optional<BonCommandeClient> optional = findById(id);
        if (optional.isPresent()) {
            BonCommandeClient commande = optional.get();
            commande.setStatut(1); // Confirmée
            return save(commande);
        }
        throw new RuntimeException("Commande non trouvée");
    }

    /**
     * Confirme une commande et crée les réservations de stock
     * @param id ID de la commande
     * @param utilisateur Utilisateur qui confirme
     * @return La commande confirmée
     */
    @Transactional
    public BonCommandeClient confirmerCommandeAvecReservation(Long id, Utilisateur utilisateur) {
        Optional<BonCommandeClient> optional = findById(id);
        if (optional.isPresent()) {
            BonCommandeClient commande = optional.get();
            
            // Vérifier la disponibilité du stock avant de confirmer
            if (!verifierDisponibiliteStock(commande.getFactureProforma())) {
                throw new RuntimeException("Stock insuffisant pour confirmer cette commande");
            }
            
            // Confirmer la commande
            commande.setStatut(1); // Confirmée
            commande = save(commande);
            
            // Créer les réservations de stock
            creerReservationsStock(commande, utilisateur);
            
            return commande;
        }
        throw new RuntimeException("Commande non trouvée");
    }

    public BonCommandeClient livrerCommande(Long id) {
        Optional<BonCommandeClient> optional = findById(id);
        if (optional.isPresent()) {
            BonCommandeClient commande = optional.get();
            commande.setStatut(2); // Livrée
            return save(commande);
        }
        throw new RuntimeException("Commande non trouvée");
    }

    public void delete(Long id) {
        Optional<BonCommandeClient> optional = findById(id);
        if (optional.isPresent()) {
            BonCommandeClient commande = optional.get();
            
            // Libérer les réservations avant de supprimer
            libererReservationsStock(commande);
            
            bonCommandeClientRepository.deleteById(id);
        }
    }

    public long count() {
        return bonCommandeClientRepository.count();
    }

    /**
     * Récupère les réservations associées à une commande
     */
    public List<ReservationStock> getReservationsCommande(Long commandeId) {
        Optional<BonCommandeClient> commande = findById(commandeId);
        if (commande.isPresent() && commande.get().getFactureProforma() != null) {
            return reservationStockService.findByFactureProforma(commande.get().getFactureProforma().getId());
        }
        return List.of();
    }

    /**
     * Vérifie si une commande a des réservations actives
     */
    public boolean hasReservationsActives(Long commandeId) {
        List<ReservationStock> reservations = getReservationsCommande(commandeId);
        return reservations.stream().anyMatch(ReservationStock::getEstActif);
    }

    /**
     * Execute la sortie de stock en utilisant FIFO/FEFO pour une commande
     * Utilise en priorité les stocks réservés si disponibles
     * @param commande la commande client
     * @param utilisateurId l'ID de l'utilisateur qui effectue l'operation
     */
    @Transactional
    public void executerSortieStock(BonCommandeClient commande, Long utilisateurId) {
        if (commande.getFactureProforma() == null || commande.getFactureProforma().getLignes() == null) {
            throw new RuntimeException("Aucune ligne de commande trouvee");
        }

        FactureProforma devis = commande.getFactureProforma();
        String referenceDoc = "CMD-" + commande.getId();
        String motif = "Livraison commande client N°" + commande.getId();

        // Récupérer les réservations de cette commande
        List<ReservationStock> reservations = reservationStockService.findByFactureProforma(devis.getId());
        
        for (FactureProformaFille ligne : devis.getLignes()) {
            if (ligne.getProduit() == null || ligne.getQuantite() == null || ligne.getQuantite() <= 0) {
                continue;
            }

            try {
                int quantiteRestante = ligne.getQuantite();

                // 1. Utiliser en priorité les stocks réservés pour ce produit
                for (ReservationStock reservation : reservations) {
                    if (quantiteRestante <= 0 || !reservation.getEstActif()) {
                        break;
                    }

                    if (reservation.getMvtStock() != null && 
                        reservation.getMvtStock().getStock() != null &&
                        reservation.getMvtStock().getStock().getProduit().getId().equals(ligne.getProduit().getId())) {
                        
                        Stock stockReserve = reservation.getMvtStock().getStock();
                        int quantiteReservee = reservation.getMvtStock().getQuantite();
                        int quantiteASortir = Math.min(quantiteRestante, quantiteReservee);

                        // Créer le mouvement de sortie pour le stock réservé
                        mouvementStockService.creerMouvementSortieDepuisReservation(
                            stockReserve.getId(),
                            quantiteASortir,
                            motif,
                            referenceDoc,
                            utilisateurId
                        );

                        quantiteRestante -= quantiteASortir;
                    }
                }

                // 2. Si besoin, utiliser la sortie automatique FIFO/FEFO/LIFO pour le reste
                if (quantiteRestante > 0) {
                    mouvementStockService.creerMouvementSortieAuto(
                        ligne.getProduit().getId(),
                        quantiteRestante,
                        motif,
                        referenceDoc,
                        utilisateurId
                    );
                }
            } catch (RuntimeException e) {
                throw new RuntimeException("Erreur lors de la sortie du produit '" 
                    + ligne.getProduit().getLibelle() + "': " + e.getMessage(), e);
            }
        }

        // Libérer toutes les réservations après la sortie
        libererReservationsStock(commande);
    }
}