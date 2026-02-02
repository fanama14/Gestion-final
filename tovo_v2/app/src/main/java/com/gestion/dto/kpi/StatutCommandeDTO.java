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
public class StatutCommandeDTO {
    private String statutCommande;
    private Long nombreCommandes;
    private BigDecimal valeurCommandes;
}
