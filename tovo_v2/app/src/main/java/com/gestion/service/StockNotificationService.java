package com.gestion.service;

import com.gestion.dto.StockNotificationDto;
import com.gestion.dto.StockNotificationDto.NotificationType;
import com.gestion.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service de notification temps réel pour le stock
 * Envoie des mises à jour WebSocket aux clients connectés
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    // Destinations WebSocket
    private static final String TOPIC_STOCK = "/topic/stock";
    private static final String TOPIC_MOUVEMENTS = "/topic/mouvements";
    private static final String TOPIC_ALERTES = "/topic/alertes";
    private static final String TOPIC_STATISTIQUES = "/topic/statistiques";

    /**
     * Notifie une mise à jour de stock
     */
    public void notifyStockUpdate(Stock stock, String action) {
        StockNotificationDto notification = buildStockNotification(stock, 
                NotificationType.STOCK_UPDATE, 
                "Stock mis à jour: " + (stock.getProduit() != null ? stock.getProduit().getLibelle() : stock.getCodeLot()) + " - " + action);
        
        sendNotification(TOPIC_STOCK, notification);
        log.info("Notification stock envoyée: {} - {}", stock.getId(), action);
    }

    /**
     * Notifie un mouvement de stock (entrée/sortie/ajustement)
     */
    public void notifyMouvement(MvtStock mouvement) {
        NotificationType type;
        String typeLibelle = mouvement.getMvtStockType() != null ? 
                mouvement.getMvtStockType().getLibelle().toLowerCase() : "";
        
        if (typeLibelle.contains("entree")) {
            type = NotificationType.MOUVEMENT_ENTREE;
        } else if (typeLibelle.contains("sortie")) {
            type = NotificationType.MOUVEMENT_SORTIE;
        } else {
            type = NotificationType.MOUVEMENT_AJUSTEMENT;
        }

        Stock stock = mouvement.getStock();
        StockNotificationDto notification = StockNotificationDto.builder()
                .type(type)
                .message("Mouvement " + typeLibelle + ": " + mouvement.getQuantite() + " unités")
                .timestamp(LocalDateTime.now())
                .stockId(stock != null ? stock.getId() : null)
                .codeLot(stock != null ? stock.getCodeLot() : null)
                .produitId(stock != null && stock.getProduit() != null ? stock.getProduit().getId() : null)
                .produitLibelle(stock != null && stock.getProduit() != null ? stock.getProduit().getLibelle() : null)
                .quantite(stock != null ? stock.getQuantite() : null)
                .quantiteDisponible(stock != null ? stock.getQuantiteDisponible() : null)
                .quantiteReservee(stock != null ? stock.getQuantiteReservee() : null)
                .mouvementId(mouvement.getId())
                .mouvementReference(mouvement.getReference())
                .mouvementType(mouvement.getMvtStockType() != null ? mouvement.getMvtStockType().getLibelle() : null)
                .mouvementQuantite(mouvement.getQuantite())
                .utilisateurId(mouvement.getUtilisateur() != null ? mouvement.getUtilisateur().getId() : null)
                .utilisateurNom(mouvement.getUtilisateur() != null ? mouvement.getUtilisateur().getNom() : null)
                .build();

        sendNotification(TOPIC_MOUVEMENTS, notification);
        sendNotification(TOPIC_STOCK, notification);
        log.info("Notification mouvement envoyée: {} - {}", mouvement.getReference(), type);
    }

    /**
     * Notifie un transfert validé
     */
    public void notifyTransfert(TransfertStock transfert) {
        Stock stock = transfert.getStock();
        StockNotificationDto notification = StockNotificationDto.builder()
                .type(NotificationType.TRANSFERT_VALIDE)
                .message("Transfert validé: " + transfert.getReference())
                .timestamp(LocalDateTime.now())
                .stockId(stock != null ? stock.getId() : null)
                .codeLot(stock != null ? stock.getCodeLot() : null)
                .produitId(stock != null && stock.getProduit() != null ? stock.getProduit().getId() : null)
                .produitLibelle(stock != null && stock.getProduit() != null ? stock.getProduit().getLibelle() : null)
                .quantite(transfert.getQuantite())
                .depotId(transfert.getEmplacementDestination() != null && 
                         transfert.getEmplacementDestination().getDepot() != null ? 
                         transfert.getEmplacementDestination().getDepot().getId() : null)
                .depotNom(transfert.getEmplacementDestination() != null && 
                          transfert.getEmplacementDestination().getDepot() != null ? 
                          transfert.getEmplacementDestination().getDepot().getNom() : null)
                .emplacementId(transfert.getEmplacementDestination() != null ? 
                               transfert.getEmplacementDestination().getId() : null)
                .emplacementCode(transfert.getEmplacementDestination() != null ? 
                                 transfert.getEmplacementDestination().getCode() : null)
                .utilisateurId(transfert.getUtilisateur() != null ? transfert.getUtilisateur().getId() : null)
                .utilisateurNom(transfert.getUtilisateur() != null ? transfert.getUtilisateur().getNom() : null)
                .build();

        sendNotification(TOPIC_STOCK, notification);
        log.info("Notification transfert envoyée: {}", transfert.getReference());
    }

    /**
     * Notifie une réservation (simplifié - la table reservation_stock n'a plus les champs détaillés)
     */
    public void notifyReservation(ReservationStock reservation, boolean created) {
        StockNotificationDto notification = StockNotificationDto.builder()
                .type(created ? NotificationType.RESERVATION_CREEE : NotificationType.RESERVATION_LIBEREE)
                .message(created ? "Réservation créée" : "Réservation libérée")
                .timestamp(LocalDateTime.now())
                .build();

        sendNotification(TOPIC_STOCK, notification);
        log.info("Notification réservation envoyée: ID {} - {}", reservation.getId(), created ? "créée" : "libérée");
    }

    /**
     * Notifie une alerte de stock (bas ou critique)
     */
    public void notifyStockAlerte(Stock stock, boolean critique) {
        StockNotificationDto notification = buildStockNotification(stock,
                critique ? NotificationType.STOCK_CRITIQUE : NotificationType.STOCK_ALERTE,
                critique ? "⚠️ STOCK CRITIQUE: " + stock.getProduit().getLibelle() + " (" + stock.getQuantite() + " restants)" :
                           "⚡ Stock bas: " + stock.getProduit().getLibelle() + " (" + stock.getQuantite() + " restants)");

        sendNotification(TOPIC_ALERTES, notification);
        sendNotification(TOPIC_STOCK, notification);
        log.warn("Alerte stock {}: {} - Qte: {}", critique ? "CRITIQUE" : "bas", 
                 stock.getProduit().getLibelle(), stock.getQuantite());
    }

    /**
     * Notifie un lot bloqué ou expiré
     */
    public void notifyLotStatus(Lot lot, boolean expire) {
        StockNotificationDto notification = StockNotificationDto.builder()
                .type(expire ? NotificationType.LOT_EXPIRE : NotificationType.LOT_BLOQUE)
                .message(expire ? "⛔ Lot expiré: " + lot.getCodeLot() : "🔒 Lot bloqué: " + lot.getCodeLot())
                .timestamp(LocalDateTime.now())
                .codeLot(lot.getCodeLot())
                .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                .produitLibelle(lot.getProduit() != null ? lot.getProduit().getLibelle() : null)
                .build();

        sendNotification(TOPIC_ALERTES, notification);
        log.warn("Lot {}: {}", expire ? "expiré" : "bloqué", lot.getCodeLot());
    }

    /**
     * Notifie une mise à jour des statistiques globales
     */
    public void notifyStatistiquesUpdate() {
        StockNotificationDto notification = StockNotificationDto.builder()
                .type(NotificationType.STOCK_UPDATE)
                .message("Statistiques mises à jour")
                .timestamp(LocalDateTime.now())
                .build();

        sendNotification(TOPIC_STATISTIQUES, notification);
    }

    /**
     * Construit une notification de stock standard
     */
    private StockNotificationDto buildStockNotification(Stock stock, NotificationType type, String message) {
        return StockNotificationDto.builder()
                .type(type)
                .message(message)
                .timestamp(LocalDateTime.now())
                .stockId(stock.getId())
                .codeLot(stock.getCodeLot())
                .produitId(stock.getProduit() != null ? stock.getProduit().getId() : null)
                .produitLibelle(stock.getProduit() != null ? stock.getProduit().getLibelle() : null)
                .quantite(stock.getQuantite())
                .quantiteDisponible(stock.getQuantiteDisponible())
                .quantiteReservee(stock.getQuantiteReservee())
                .valeurStock(stock.getValeurStock())
                .depotId(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null ? 
                         stock.getEmplacement().getDepot().getId() : null)
                .depotNom(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null ? 
                          stock.getEmplacement().getDepot().getNom() : null)
                .emplacementId(stock.getEmplacement() != null ? stock.getEmplacement().getId() : null)
                .emplacementCode(stock.getEmplacement() != null ? stock.getEmplacement().getCode() : null)
                .build();
    }

    /**
     * Envoie une notification sur un topic WebSocket
     */
    private void sendNotification(String destination, StockNotificationDto notification) {
        try {
            messagingTemplate.convertAndSend(destination, notification);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de la notification WebSocket vers {}: {}", destination, e.getMessage());
        }
    }
}
