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
public class CycleTimeAchatDTO {
    private LocalDate mois;
    private BigDecimal medianeJours;
    private BigDecimal p90Jours;
    private BigDecimal moyenneJours;
    private Long nombreCommandes;
}
