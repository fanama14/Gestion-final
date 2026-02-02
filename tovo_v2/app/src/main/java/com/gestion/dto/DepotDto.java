package com.gestion.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepotDto {
    private Long id;
    private String code;
    private String nom;
    private String adresse;
    private Boolean estActif;
    private Boolean estPrincipal;
    
    private Long siteId;
    private String siteLibelle;
    
    private long nombreEmplacements;
    private long emplacementsActifs;
    private Integer quantiteTotaleStock;
}
