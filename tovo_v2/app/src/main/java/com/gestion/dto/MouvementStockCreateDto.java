package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementStockCreateDto {
    private Long stockId;
    private Long produitId;
    private Long emplacementSourceId;
    private Long emplacementDestinationId;
    private Long mvtStockTypeId;
    private Long lotId;
    private String typeLibelle;
    private Integer quantite;
    private BigDecimal prixUnitaire;
    private String motif;
    private String documentReference;
    private String codeLot;
    private LocalDate dateDlc;
    private LocalDate dateDluo;
}
