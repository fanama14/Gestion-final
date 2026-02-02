package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour les totaux de valorisation du stock
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValorisationGlobaleDto {
    
    // Totaux globaux
    private Long totalLignesStock;
    private Long totalProduits;
    private Long totalLots;
    private Integer quantiteTotale;
    
    // Valorisation totale
    private BigDecimal valeurTotaleCoutReel;
    private BigDecimal valeurTotaleCmup;
    private BigDecimal ecartValorisation; // valeurTotaleCmup - valeurTotaleCoutReel
    
    // Statistiques par méthode de sortie
    private Long produitsMethodeFifo;
    private Long produitsMethodeLifo;
    private Long produitsMethodeFefo;
    
    // Détails par ligne
    private List<ValorisationStockDto> details;
}
