package com.gestion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandeClientDto {
    private Long id;
    private LocalDate dateCreation;
    private Integer statut;
    private String statutLibelle;
    private Long factureProformaId;
    private DevisDto devis;
    private boolean stockReserve;
    private boolean stockDisponible;
}