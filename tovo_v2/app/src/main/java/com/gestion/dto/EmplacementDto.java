package com.gestion.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmplacementDto {
    private Long id;
    private String code;
    private String libelle;
    private String typeEmplacement;
    private Integer capaciteMax;
    private Boolean estActif;
    private String allee;
    private String rangee;
    private String niveau;
    private String codeComplet;
    
    private Long depotId;
    private String depotNom;
    private String siteLibelle;
    
    private Integer quantiteStock;
    private Integer tauxOccupation;
}
