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
public class BacklogDTO {
    private Long produitId;
    private String produit;
    private Long commandesEnAttente;
    private Integer quantiteDemandee;
    private Integer stockDisponible;
    private Integer manque;
    private BigDecimal caPerdu;
}
