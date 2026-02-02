package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "emplacement_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmplacementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_emplacement_stock")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_emplacement", nullable = false)
    private Emplacement emplacement;

    @ManyToOne
    @JoinColumn(name = "id_stock", nullable = false)
    private Stock stock;
}
