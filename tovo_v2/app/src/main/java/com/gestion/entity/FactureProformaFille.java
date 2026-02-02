package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "facture_proforma_fille")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureProformaFille {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture_proforma_fille")
    private Long id;

    @Column(name = "quantite")
    private Integer quantite;

    @Column(name = "prix_unitaire", precision = 15, scale = 2)
    private BigDecimal prixUnitaire;

    @ManyToOne
    @JoinColumn(name = "id_produit", nullable = false)
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "id_facture_proforma", nullable = false)
    private FactureProforma factureProforma;

    public BigDecimal getMontantLigne() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}
