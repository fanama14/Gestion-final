package com.gestion.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour la préparation d'un bon de réception
 * Contient les détails enrichis avec dates et emplacement
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreparerBonReceptionDto {
    private Long bonReceptionId;
    private List<LignePreparationDto> lignes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LignePreparationDto {
        private Long articleId;
        private String articleLibelle;
        private Integer quantite;
        private Integer quantiteCommandee;  // Quantité du BC (lecture seule)
        private Integer quantiteRecue;      // Saisie par magasinier
        private LocalDate dateDlc;
        private LocalDate dateDluo;
        private LocalDate dateFabrication;
        private Long depotId;
        private Long emplacementId;
        
        // Helper pour calculer l'écart
        public Integer getEcart() {
            if (quantiteRecue == null || quantiteCommandee == null) {
                return null;
            }
            return quantiteRecue - quantiteCommandee;
        }
    }
}
