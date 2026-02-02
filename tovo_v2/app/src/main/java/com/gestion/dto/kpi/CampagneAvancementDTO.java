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
public class CampagneAvancementDTO {
    private Long campagneId;
    private String campagne;
    private String statut;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long depotsCibles;
    private Long comptagesRealises;
    private Long comptagesAttendus;
    private BigDecimal tauxCompletionPct;
}
