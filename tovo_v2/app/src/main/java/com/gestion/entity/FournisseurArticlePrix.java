package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fournisseur_article_prix")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FournisseurArticlePrix {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fournisseur_article_prix")
    private Long id;

    @Column(name = "montant", precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "est_actif")
    private Boolean estActif;

    @ManyToOne
    @JoinColumn(name = "id_arcticle", nullable = false)
    private Article article;

    @ManyToOne
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;
}
