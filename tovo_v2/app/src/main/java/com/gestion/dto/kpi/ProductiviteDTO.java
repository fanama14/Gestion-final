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
public class ProductiviteDTO {
    private Long utilisateurId;
    private String magasinier;
    private LocalDate jour;
    private Long lignesPreparees;
    private BigDecimal lignesParHeure;
}
