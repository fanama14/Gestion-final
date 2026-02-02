package com.gestion.dto.kpi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO global pour regrouper les KPIs clés d'un dashboard
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryDTO {
    
    // Chiffres globaux
    private BigDecimal chiffreAffairesTotal;
    private BigDecimal chiffreAffairesMoisPrecedent;
    private BigDecimal evolutionCaPct;
    
    private BigDecimal margeBruteGlobale;
    private BigDecimal margePctGlobale;
    
    private BigDecimal valeurStockTotale;
    private BigDecimal evolutionStockPct;
    
    private BigDecimal rotationStockMoyenne;
    
    // Achats
    private Long demandesAchatEnCours;
    private Long commandesFournisseursEnCours;
    private BigDecimal cycleTimeMoyen;
    private BigDecimal tauxConformiteGlobal;
    
    // Stock
    private BigDecimal tauxPrecisionStock;
    private Long produitsDlcProche;
    private Long produitsObsoletes;
    private BigDecimal valeurRisqueObsolescence;
    
    // Ventes
    private Long commandesClientEnCours;
    private Long commandesClientLivrees;
    private Long commandesClientEnRetard;
    private BigDecimal tauxAnnulationCommandes;
    
    // Inventaire
    private Long campagnesOuvertes;
    private Long ecartsNonResolus;
    private Long ajustementsEnAttente;
    
    // Finance
    private Long facturesBloquees;
    private BigDecimal valeurFacturesBloquees;
    private BigDecimal ecartStockComptableOperationnel;
}
