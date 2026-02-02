package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mvt_stock_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MvtStockType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mvt_stock_type")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;
}
