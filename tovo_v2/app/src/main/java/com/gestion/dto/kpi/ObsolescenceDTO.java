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
public class ObsolescenceDTO {
    private Long stockId;
    private Long produitId;
    private String produit;
    private String codeLot;
    private Integer stockActuel;
    private LocalDate dateDlc;
    private Long joursSansMouvement;
    private BigDecimal valeurRisque;
    private String statutRisque; // DLC_PROCHE, OBSOLÈTE, DORMANT, OK
}
