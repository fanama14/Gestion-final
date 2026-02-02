package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockStatistiquesDto {
    private long totalStocks;
    private long stocksDisponibles;
    private long stocksReserves;
    private long stocksBloques;
    private long stocksExpires;
    private long stocksProcheDlc;
    private long stocksBas;
    private long stocksCritiques;
    
    private Integer quantiteTotale;
    private Integer quantiteDisponible;
    private Integer quantiteReservee;
    
    private BigDecimal valeurTotaleStock;
    
    private long totalProduits;
    private long totalDepots;
    private long totalEmplacements;
    private long totalLots;
    
    private long mouvementsJour;
    private long mouvementsSemaine;
    private long mouvementsMois;
}
