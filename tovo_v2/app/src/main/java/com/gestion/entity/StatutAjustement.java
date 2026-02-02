package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "statut_ajustement")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatutAjustement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_statut_ajustement")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;
}
