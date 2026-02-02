package com.gestion.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockSnapshotDto {
    private Long idStock;
    private Long idDepot;
    private Long idEmplacement;
    private Integer quantite;
    private LocalDate date;
}
