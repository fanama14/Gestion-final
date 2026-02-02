package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreerBonCommandeCorrectifDto {
    
    private Long bonReceptionId;
    private Long bonCommandeParentId;
    private List<String> articlesMaquants; // IDs des articles manquants sélectionnés
    private List<Long> articleIds; // IDs des articles sélectionnés
    private List<Integer> quantites; // Quantités manquantes correspondantes
    private String commentaire;
    private BigDecimal montantBcOriginal; // Nouveau montant saisi pour le BC original
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneCorrectifDto {
        private Long articleId;
        private Integer quantite; // Quantité manquante
        private String commentaire;
    }
}
