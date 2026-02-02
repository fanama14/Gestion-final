package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "urgence_demande")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrgenceDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_urgence")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;
}
