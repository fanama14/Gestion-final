package com.gestion.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LotDto {
    private Long id;
    private String codeLot;
    private String numeroLotFournisseur;
    private LocalDate dateReception;
    private LocalDate dateDlc;
    private LocalDate dateDluo;
    private LocalDate dateFabrication;
    private String origine;
    private String certificat;
    private Boolean estBloque;
    private String motifBlocage;
    private LocalDate dateBlocage;
    private String notes;
    private LocalDateTime dateCreation;
    
    // Produit
    private Long produitId;
    private String produitCode;
    private String produitLibelle;
    
    // Fournisseur
    private Long fournisseurId;
    private String fournisseurNom;
    
    // Utilisateur
    private Long utilisateurId;
    private String utilisateurNom;
    
    // Quantite totale en stock
    private Integer quantiteTotale;
    
    // Indicateurs
    private boolean expire;
    private boolean procheDlc;
    private int joursAvantExpiration;
}
