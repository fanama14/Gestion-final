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
public class OTDFournisseurDTO {
    private Long fournisseurId;
    private String fournisseur;
    private Long totalCommandes;
    private Long livraisonsATemps;
    private BigDecimal otdPct;
    private BigDecimal delaiMoyenJours;
}
