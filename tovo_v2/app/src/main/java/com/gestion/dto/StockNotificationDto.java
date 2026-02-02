package com.gestion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour les notifications temps réel de stock
 * Envoyé via WebSocket lors des changements de stock
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockNotificationDto {

    public enum NotificationType {
        STOCK_UPDATE,       // Mise à jour de quantité
        STOCK_CREATED,      // Nouveau stock créé
        STOCK_DELETED,      // Stock supprimé
        MOUVEMENT_ENTREE,   // Mouvement d'entrée
        MOUVEMENT_SORTIE,   // Mouvement de sortie
        MOUVEMENT_AJUSTEMENT, // Ajustement
        TRANSFERT_VALIDE,   // Transfert validé
        RESERVATION_CREEE,  // Réservation créée
        RESERVATION_LIBEREE, // Réservation libérée
        LOT_BLOQUE,         // Lot bloqué
        LOT_EXPIRE,         // Lot expiré
        STOCK_ALERTE,       // Alerte stock bas
        STOCK_CRITIQUE      // Alerte stock critique
    }

    private NotificationType type;
    private String message;
    private LocalDateTime timestamp;
    
    // Informations sur le stock concerné
    private Long stockId;
    private String codeLot;
    private Long produitId;
    private String produitLibelle;
    private Integer quantite;
    private Integer quantiteDisponible;
    private Integer quantiteReservee;
    private BigDecimal valeurStock;
    
    // Informations sur l'emplacement
    private Long depotId;
    private String depotNom;
    private Long emplacementId;
    private String emplacementCode;
    
    // Informations sur le mouvement (si applicable)
    private Long mouvementId;
    private String mouvementReference;
    private String mouvementType;
    private Integer mouvementQuantite;
    
    // Informations sur l'utilisateur
    private Long utilisateurId;
    private String utilisateurNom;

    /**
     * Crée une notification simple avec message
     */
    public static StockNotificationDto simple(NotificationType type, String message) {
        return StockNotificationDto.builder()
                .type(type)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
