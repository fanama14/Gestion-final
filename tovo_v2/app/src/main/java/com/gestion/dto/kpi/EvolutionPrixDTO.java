package com.gestion.dto.kpi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvolutionPrixDTO {
    private Long articleId;
    private String article;
    private Long fournisseurId;
    private String fournisseur;
    private LocalDate dateCreation;
    private BigDecimal prixUnitaire;
    private BigDecimal prixPrecedent;
    private BigDecimal variationPct;
}
