package com.gestion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour afficher un bon de réception avec ses détails
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonReceptionDto {

    private Long id;
    private String reference;
    private LocalDate dateCreation;
    private String statut;
    
    // Bon de commande associé
    private Long bonCommandeId;
    private String bonCommandeReference;
    
    // Fournisseur
    private Long fournisseurId;
    private String fournisseurNom;
    
    // Utilisateur
    private Long utilisateurId;
    private String utilisateurNom;
    
    // Détails
    private List<BonReceptionDetailDto> details;
    
    // Lots générés
    private List<LotDto> lotsGeneres;
    
    // Statistiques
    private Integer totalLignes;
    private Integer totalQuantite;
    private BigDecimal valeurTotale;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BonReceptionDetailDto {
        private Long id;
        private Long articleId;
        private String articleLibelle;
        private Long produitId;
        private String produitLibelle;
        private Integer quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal montant;
        
        // Lot généré
        private Long lotId;
        private String numeroLot;
        
        // Stock créé
        private Long stockId;
        private String stockCodeLot;
    }
}
