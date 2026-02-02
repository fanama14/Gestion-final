package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockDto {
    private Long id;
    private String codeLot;
    private LocalDate dateDlc;
    private LocalDate dateDluo;
    private Integer quantite;
    private Integer quantiteReservee;
    private Integer quantiteDisponible;
    private BigDecimal prixUnitaire;
    private BigDecimal valeurStock;
    private String statut;
    
    // Produit
    private Long produitId;
    private String produitCode;
    private String produitLibelle;
    private String uniteLibelle;
    
    // Lot
    private Long lotId;
    private String numeroLot;
    
    // Emplacement
    private Long emplacementId;
    private String emplacementCode;
    private Long depotId;
    private String depotNom;
    private String siteLibelle;
    
    // Indicateurs
    private boolean expire;
    private boolean procheDlc;
    private boolean stockBas;
    private boolean stockCritique;
}
