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
public class VariationMargeDTO {
    private LocalDate mois;
    private BigDecimal chiffreAffaires;
    private BigDecimal cout;
    private BigDecimal margeBrute;
    private BigDecimal margePct;
    private BigDecimal margePctPrecedent;
    private BigDecimal variationMargePct;
}
