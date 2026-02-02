package com.gestion.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccepterReceptionPartielleDto {
    
    private boolean adapterPrix; // true = adapter avec saisie manuelle, false = garder ancien prix
    private String commentaire;
    private BigDecimal nouveauMontant; // Montant saisi manuellement par le magasinier
}
