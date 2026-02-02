package com.gestion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaiementDto {
    private Long id;
    private LocalDate dateCreation;
    private Integer statut;
    private String statutLibelle;
    private Long factureProformaId;
    private Long mouvementCaisseId;
    private BigDecimal montant;
    private String modePaiement;
    private List<PaiementDetailDto> details;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaiementDetailDto {
        private Long id;
        private BigDecimal montant;
        private String modePaiementLibelle;
    }
}