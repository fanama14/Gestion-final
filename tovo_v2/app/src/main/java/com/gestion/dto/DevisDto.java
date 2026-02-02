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
public class DevisDto {
    private Long id;
    private LocalDate dateCreation;
    private String nomClient;
    private Long clientId;
    private String clientNom;
    private Long utilisateurId;
    private String utilisateurNom;
    private List<DevisLigneDto> lignes;
    private BigDecimal montantTotal;
    private String statut; // "Brouillon", "Envoyé", "Accepté", "Refusé"

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DevisLigneDto {
        private Long id;
        private Long produitId;
        private String produitLibelle;
        private Integer quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal montantLigne;
    }
}