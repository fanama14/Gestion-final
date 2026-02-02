package com.gestion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour la création d'un bon de réception avec génération automatique des lots
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonReceptionCreateDto {

    private Long bonCommandeId;
    private String observations;
    private List<LigneReceptionDto> lignes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LigneReceptionDto {
        private Long articleId;
        private Long produitId;  // Si lié à un produit
        private Integer quantiteRecue;
        private BigDecimal prixUnitaire;
        
        // Informations lot (optionnelles, générées automatiquement si non fournies)
        private String numeroLot;
        private LocalDate dateDlc;
        private LocalDate dateDluo;
        private LocalDate dateFabrication;
        
        // Emplacement de stockage
        private Long emplacementId;
    }
}
