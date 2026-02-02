package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "type_mouvement_caisse")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TypeMouvementCaisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_mouvement_caisse")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;
}
