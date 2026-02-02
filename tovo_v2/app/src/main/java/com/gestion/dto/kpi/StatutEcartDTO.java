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
public class StatutEcartDTO {
    private String statutEcart;
    private Long nombreEcarts;
    private Integer ecartTotalQuantite;
    private BigDecimal ecartTotalValeur;
    private BigDecimal ecartMoyenValeur;
    private Long ajustementsProposés;
    private Long ajustementsApprouves;
}
