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
public class MargeBruteDTO {
    private String produit;
    private BigDecimal chiffreAffaires;
    private BigDecimal coutAchat;
    private BigDecimal margeBrute;
    private BigDecimal margePct;
}
