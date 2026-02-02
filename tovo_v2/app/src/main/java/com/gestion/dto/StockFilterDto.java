package com.gestion.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockFilterDto {
    private Long produitId;
    private Long depotId;
    private Long emplacementId;
    private Long lotId;
    private String codeLot;
    private String statut;
    private Boolean stockDisponible;
    private Boolean stockReserve;
    private Boolean stockExpire;
    private Boolean stockProcheDlc;
    private Boolean stockBas;
    private Boolean stockBloque;
    private List<Long> produitIds;
    private List<Long> depotIds;
    private List<Long> emplacementIds;
    
    // Pagination
    private Integer page;
    private Integer size;
    
    // Tri
    private String sortBy;
    private String sortDirection;
}
