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
public class ValeurStockDTO {
    private String depot;
    private BigDecimal valeurStockTotal;
    private Long nombreLots;
    private LocalDate mois;
    private BigDecimal variationValeur;
    private BigDecimal evolutionPct;
}
