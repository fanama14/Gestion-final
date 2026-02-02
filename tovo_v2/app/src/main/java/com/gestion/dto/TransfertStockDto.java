package com.gestion.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransfertStockDto {
    private Long id;
    private String reference;
    private Integer quantite;
    private LocalDateTime dateTransfert;
    private String motif;
    private String statut;
    
    // Stock
    private Long stockId;
    private String stockCodeLot;
    private String produitLibelle;
    
    // Emplacements
    private Long emplacementSourceId;
    private String emplacementSourceCode;
    private String depotSourceNom;
    private Long emplacementDestinationId;
    private String emplacementDestinationCode;
    private String depotDestinationNom;
    
    // Utilisateur
    private Long utilisateurId;
    private String utilisateurNom;
}
