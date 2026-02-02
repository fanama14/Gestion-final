package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "ajustement_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AjustementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ajustement_stock")
    private Long id;

    @Column(name = "ancienne_quantite")
    private Integer ancienneQuantite;

    @Column(name = "nouvelle_quantite")
    private Integer nouvelleQuantite;

    @Column(name = "raison", length = 255)
    private String raison;

    @Column(name = "justification", length = 255)
    private String justification;

    @Column(name = "date_proposition")
    private LocalDate dateProposition;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    @Column(name = "commentaire_rejet", length = 255)
    private String commentaireRejet;

    @ManyToOne
    @JoinColumn(name = "id_statut_ajustement", nullable = false)
    private StatutAjustement statut;

    @OneToOne
    @JoinColumn(name = "id_ecart_inventaire", nullable = false)
    private EcartInventaire ecart;

    @ManyToOne
    @JoinColumn(name = "id_propose_par", nullable = false)
    private Utilisateur proposePar;

    @ManyToOne
    @JoinColumn(name = "id_valide_par")
    private Utilisateur valideePar;
}
