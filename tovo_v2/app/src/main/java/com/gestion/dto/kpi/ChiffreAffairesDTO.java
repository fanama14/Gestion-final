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
public class ChiffreAffairesDTO {
    private String site;
    private LocalDate mois;
    private BigDecimal chiffreAffaires;
    private BigDecimal chiffreAffairesPrecedent;
    private BigDecimal evolutionPct;
    
    // Pour le CA par client
    private Long clientId;
    private String clientNom;
}
