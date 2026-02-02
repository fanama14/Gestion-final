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
public class LitigeFactureDTO {
    private LocalDate mois;
    private Long totalFactures;
    private Long facturesAvecLitige;
    private BigDecimal tauxLitigePct;
    private BigDecimal valeurEcarts;
}
