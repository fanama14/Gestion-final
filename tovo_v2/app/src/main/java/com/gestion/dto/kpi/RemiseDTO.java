package com.gestion.dto.kpi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RemiseDTO {
    private Long utilisateurId;
    private String commercial;
    private Long clientId;
    private String client;
    private Long produitId;
    private String produit;
    private BigDecimal prixCatalogue;
    private BigDecimal prixFacture;
    private BigDecimal remisePct;
    private String niveauRemise; // OK, ALERTE, EXCEPTION
}
