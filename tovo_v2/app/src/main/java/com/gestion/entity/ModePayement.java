package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mode_payement")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModePayement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mode_payement")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;
}
