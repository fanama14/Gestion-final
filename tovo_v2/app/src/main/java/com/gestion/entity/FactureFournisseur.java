package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "facture_fournisseur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture_fournisseur")
    private Long id;

    @Column(name = "montant", precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "est_valide")
    private Boolean estValide;

    @ManyToOne
    @JoinColumn(name = "id_mouvement_caisse")
    private MouvementCaisse mouvementCaisse;

    @ManyToOne
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;
}
