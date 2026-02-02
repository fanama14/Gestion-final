package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EcartDto {
    private Long articleId;
    private String articleLibelle;
    private Integer quantiteCommandee;
    private Integer quantiteRecue;
    private Integer ecart;
    private String type; // "SURPLUS" ou "MANQUANT"
    private BigDecimal prixUnitaire;
}
