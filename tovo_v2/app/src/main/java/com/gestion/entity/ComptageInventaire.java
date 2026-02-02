package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "comptage_inventaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComptageInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comptage_inventaire")
    private Long id;

    @Column(name = "quantite_systeme")
    private Integer quantiteSysteme;

    @Column(name = "quantite_reelle")
    private Integer quantiteReelle;

    @Column(name = "date_saisie")
    private LocalDate dateSaisie;

    @ManyToOne
    @JoinColumn(name = "id_campagne_inventaire", nullable = false)
    private CampagneInventaire campagne;

    @ManyToOne
    @JoinColumn(name = "id_stock", nullable = false)
    private Stock stock;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @OneToOne(mappedBy = "comptage", cascade = CascadeType.ALL)
    private EcartInventaire ecart;
}
