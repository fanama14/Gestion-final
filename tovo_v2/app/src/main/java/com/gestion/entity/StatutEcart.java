package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "statut_ecart")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatutEcart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_statut_ecart")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;
}
