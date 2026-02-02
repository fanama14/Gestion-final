package com.gestion.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MvtStockDto {
    private Long id;
    private String reference;
    private Integer quantite;
    private LocalDate dateCreation;
    private LocalDateTime dateHeureCreation;
    private String motif;
    private String documentReference;
    
    // Type
    private Long mvtStockTypeId;
    private String typeLibelle;
    
    // Stock
    private Long stockId;
    private String stockCodeLot;
    private String produitLibelle;
    
    // Utilisateur
    private Long utilisateurId;
    private String utilisateurNom;
    
    // Emplacements
    private Long emplacementSourceId;
    private String emplacementSourceCode;
    private Long emplacementDestinationId;
    private String emplacementDestinationCode;
}
