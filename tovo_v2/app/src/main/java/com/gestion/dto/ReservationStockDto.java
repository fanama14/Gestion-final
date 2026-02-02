package com.gestion.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationStockDto {
    private Long id;
    private LocalDate dateCreation;
    private Boolean estActif;
    
    // Documents lies
    private Long factureProformaId;
    private Long mvtStockId;
    
    // Infos stock
    private Long stockId;
    private String stockCodeLot;
    private String produitLibelle;
    private Integer quantiteReservee;
}
