package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO pour l'affichage de la valorisation du stock
 * Contient les informations détaillées de chaque ligne de stock avec valorisation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValorisationStockDto {
    
    // Identifiants
    private Long stockId;
    private Long produitId;
    private Long lotId;
    
    // Informations produit
    private String produitCode;
    private String produitLibelle;
    private String uniteLibelle;
    private String methodeSortie; // FIFO, LIFO, FEFO
    
    // Informations lot
    private String codeLot;
    private String numeroLot;
    private LocalDate dateDlc;
    private LocalDate dateDluo;
    
    // Informations emplacement
    private Long emplacementId;
    private String emplacementCode;
    private Long depotId;
    private String depotNom;
    
    // Quantités
    private Integer quantite;
    private Integer quantiteReservee;
    private Integer quantiteDisponible;
    
    // Prix et valorisation
    private BigDecimal prixUnitaireReel;  // Prix d'achat réel du lot
    private BigDecimal cmup;               // CMUP du produit
    private BigDecimal valeurCoutReel;     // quantite * prixUnitaireReel
    private BigDecimal valeurCmup;         // quantite * cmup
    
    // Statut
    private String statut;
    private boolean expire;
    private boolean procheDlc;
    
    // Ordre de sortie selon méthode
    private Integer ordreSortie; // 1 = premier à sortir, 2 = deuxième, etc.
}
