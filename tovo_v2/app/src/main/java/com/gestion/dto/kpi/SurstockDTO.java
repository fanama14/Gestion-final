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
public class SurstockDTO {
    private Long produitId;
    private String produit;
    private Integer stockActuel;
    private BigDecimal consommationMensuelle;
    private BigDecimal moisCouverture;
    private BigDecimal valeurImmobilisee;
    private LocalDate premiereDlc;
    private String risque; // SURSTOCK, DLC_PROCHE, OBSOLETE
}
