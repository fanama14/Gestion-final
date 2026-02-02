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
public class PrecisionStockDTO {
    private Long produitId;
    private String produit;
    private Integer quantiteSysteme;
    private Integer quantiteReelle;
    private Integer ecart;
    private BigDecimal ecartPct;
    private String niveauPrecision; // PRÉCIS, ACCEPTABLE, IMPRÉCIS
}
