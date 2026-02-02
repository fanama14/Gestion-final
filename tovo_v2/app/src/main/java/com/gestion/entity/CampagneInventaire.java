package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "campagne_inventaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CampagneInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_campagne_inventaire")
    private Long id;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "description", length = 255)
    private String description;

    @ManyToOne
    @JoinColumn(name = "id_statut_campagne", nullable = false)
    private StatutCampagne statut;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToMany
    @JoinTable(
        name = "campagne_depot",
        joinColumns = @JoinColumn(name = "id_campagne_inventaire"),
        inverseJoinColumns = @JoinColumn(name = "id_depot")
    )
    @Builder.Default
    private List<Depot> depots = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "campagne_produit",
        joinColumns = @JoinColumn(name = "id_campagne_inventaire"),
        inverseJoinColumns = @JoinColumn(name = "id_produit")
    )
    @Builder.Default
    private List<Produit> produits = new ArrayList<>();

    @OneToMany(mappedBy = "campagne", cascade = CascadeType.ALL)
    @Builder.Default
    private List<ComptageInventaire> comptages = new ArrayList<>();
}
