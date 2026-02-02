package com.gestion.service;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservationStockService {

    private final ReservationStockRepository reservationStockRepository;
    private final StockRepository stockRepository;
    private final MvtStockRepository mvtStockRepository;
    private final MvtStockTypeRepository mvtStockTypeRepository;

    public List<ReservationStock> findAll() {
        return reservationStockRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<ReservationStock> findById(Long id) {
        return reservationStockRepository.findById(id);
    }

    public List<ReservationStock> findActives() {
        return reservationStockRepository.findByEstActifTrue();
    }

    public List<ReservationStock> findByFactureProforma(Long factureProformaId) {
        return reservationStockRepository.findByFactureProformaId(factureProformaId);
    }

    public List<ReservationStock> findByMvtStock(Long mvtStockId) {
        return reservationStockRepository.findByMvtStockId(mvtStockId);
    }

    public ReservationStock save(ReservationStock reservation) {
        return reservationStockRepository.save(reservation);
    }

    /**
     * Créer une réservation de stock
     */
    public ReservationStock creerReservation(Long stockId, Integer quantite, Long factureProformaId, 
                                              FactureProforma factureProforma, Utilisateur utilisateur) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock non trouvé"));

        // Vérifier la disponibilité
        if (stock.getQuantiteDisponible() < quantite) {
            throw new RuntimeException("Quantité insuffisante. Disponible: " + stock.getQuantiteDisponible());
        }

        // Mettre à jour la quantité réservée du stock
        stock.setQuantiteReservee(stock.getQuantiteReservee() + quantite);
        stockRepository.save(stock);
        
        log.info("Réservation créée - Stock {}: quantité réservée mise à jour de {} à {}", 
                stockId, stock.getQuantiteReservee() - quantite, stock.getQuantiteReservee());

        // Créer le type de mouvement si nécessaire
        MvtStockType typeReservation = mvtStockTypeRepository.findByLibelle("Reservation")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Reservation");
                    return mvtStockTypeRepository.save(type);
                });

        // Créer le mouvement de stock (quantité négative car réservée)
        MvtStock mvtStock = MvtStock.builder()
                .reference("RES-" + LocalDate.now().toString().replace("-", "") + "-" + 
                          java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .quantite(-quantite)
                .mvtStockType(typeReservation)
                .stock(stock)
                .utilisateur(utilisateur)
                .motif("Réservation pour facture proforma #" + factureProformaId)
                .build();
        mvtStock = mvtStockRepository.save(mvtStock);

        // Créer la réservation
        ReservationStock reservation = ReservationStock.builder()
                .factureProforma(factureProforma)
                .mvtStock(mvtStock)
                .estActif(true)
                .dateCreation(LocalDate.now())
                .build();

        return reservationStockRepository.save(reservation);
    }

    /**
     * Libérer une réservation (annuler)
     */
    public void libererReservation(Long reservationId) {
        ReservationStock reservation = reservationStockRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        if (!reservation.getEstActif()) {
            throw new RuntimeException("Cette réservation est déjà libérée");
        }

        // Récupérer le mouvement de stock pour connaître la quantité
        MvtStock mvtStock = reservation.getMvtStock();
        if (mvtStock != null && mvtStock.getStock() != null) {
            Stock stock = mvtStock.getStock();
            Integer quantiteReservee = Math.abs(mvtStock.getQuantite());
            
            // Libérer la quantité réservée
            stock.setQuantiteReservee(Math.max(0, stock.getQuantiteReservee() - quantiteReservee));
            stockRepository.save(stock);
            
            log.info("Réservation {} libérée - Stock {}: quantité réservée réduite de {}", 
                    reservationId, stock.getId(), quantiteReservee);
        }

        // Désactiver la réservation
        reservation.setEstActif(false);
        reservationStockRepository.save(reservation);
    }

    /**
     * Libérer toutes les réservations d'une facture proforma
     */
    public void libererReservationsProforma(Long factureProformaId) {
        List<ReservationStock> reservations = reservationStockRepository.findByFactureProformaId(factureProformaId);
        for (ReservationStock reservation : reservations) {
            if (reservation.getEstActif()) {
                libererReservation(reservation.getId());
            }
        }
    }

    /**
     * Confirmer une réservation (lors de la vente effective)
     * La quantité réservée devient une sortie définitive
     */
    public void confirmerReservation(Long reservationId) {
        ReservationStock reservation = reservationStockRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        if (!reservation.getEstActif()) {
            throw new RuntimeException("Cette réservation n'est plus active");
        }

        MvtStock mvtStock = reservation.getMvtStock();
        if (mvtStock != null && mvtStock.getStock() != null) {
            Stock stock = mvtStock.getStock();
            Integer quantite = Math.abs(mvtStock.getQuantite());
            
            // Retirer de la quantité réservée
            stock.setQuantiteReservee(Math.max(0, stock.getQuantiteReservee() - quantite));
            
            // Retirer de la quantité totale (sortie effective)
            stock.setQuantite(stock.getQuantite() - quantite);
            stock.calculerValeurStock();
            stockRepository.save(stock);
            
            log.info("Réservation {} confirmée - Stock {}: sortie effective de {} unités", 
                    reservationId, stock.getId(), quantite);
        }

        // Désactiver la réservation
        reservation.setEstActif(false);
        reservationStockRepository.save(reservation);
    }

    public void delete(Long id) {
        ReservationStock reservation = reservationStockRepository.findById(id).orElse(null);
        if (reservation != null && reservation.getEstActif()) {
            libererReservation(id);
        }
        reservationStockRepository.deleteById(id);
    }

    public long count() {
        return reservationStockRepository.count();
    }

    public long countActives() {
        return reservationStockRepository.findByEstActifTrue().size();
    }

    // Conversion DTO simplifiée
    public ReservationStockDto toDto(ReservationStock reservation) {
        ReservationStockDto.ReservationStockDtoBuilder builder = ReservationStockDto.builder()
                .id(reservation.getId())
                .dateCreation(reservation.getDateCreation())
                .estActif(reservation.getEstActif())
                .factureProformaId(reservation.getFactureProforma() != null ? reservation.getFactureProforma().getId() : null)
                .mvtStockId(reservation.getMvtStock() != null ? reservation.getMvtStock().getId() : null);
        
        // Ajouter les infos du mouvement de stock si disponible
        if (reservation.getMvtStock() != null) {
            MvtStock mvt = reservation.getMvtStock();
            builder.quantiteReservee(Math.abs(mvt.getQuantite()));
            
            if (mvt.getStock() != null) {
                Stock stock = mvt.getStock();
                builder.stockId(stock.getId())
                       .stockCodeLot(stock.getCodeLot())
                       .produitLibelle(stock.getProduit() != null ? stock.getProduit().getLibelle() : null);
            }
        }
        
        return builder.build();
    }

    public List<ReservationStockDto> toDtoList(List<ReservationStock> reservations) {
        return reservations.stream().map(this::toDto).collect(Collectors.toList());
    }
}
