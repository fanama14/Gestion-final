package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "facture_payement")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacturePayement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture_payement")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement;

    @Column(name = "montant", precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "mode_paiement", length = 50)
    private String modePaiement;

    @Column(name = "reference", length = 100)
    private String reference;

    @Column(name = "statut")
    private Integer statut;

    @ManyToOne
    @JoinColumn(name = "id_mouvement_caisse", nullable = false)
    private MouvementCaisse mouvementCaisse;

    @ManyToOne
    @JoinColumn(name = "id_facture_proforma", nullable = false)
    private FactureProforma factureProforma;

    @ManyToMany
    @JoinTable(
        name = "asso_32",
        joinColumns = @JoinColumn(name = "id_facture_payement"),
        inverseJoinColumns = @JoinColumn(name = "id_facture_payement_fille")
    )
    private List<FacturePayementFille> filles;
}