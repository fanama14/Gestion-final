package com.gestion.dto.kpi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConcentrationFournisseurDTO {
    private Long fournisseurId;
    private String fournisseur;
    private BigDecimal montantTotal;
    private Long nombreCommandes;
    private BigDecimal partAchatPct;
    private BigDecimal cumulPct;
    private String alerteRisque; // FAIBLE, MODÉRÉ, ÉLEVÉ
}
