package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "produit")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produit")
    private Long id;

    @Column(name = "code", length = 50, unique = true)
    private String code;

    @Column(name = "libelle", length = 50)
    private String libelle;

    @Column(name = "est_actif")
    private Boolean estActif;

    @Column(name = "prix", precision = 15, scale = 2)
    private BigDecimal prix;

    @Column(name = "seuil_alerte")
    private Integer seuilAlerte;

    @Column(name = "seuil_critique")
    private Integer seuilCritique;

    @Column(name = "gestion_lot")
    private Boolean gestionLot;

    @Column(name = "gestion_dlc")
    private Boolean gestionDlc;

    @Enumerated(EnumType.STRING)
    @Column(name = "methode_sortie", length = 10)
    private MethodeSortie methodeSortie;

    @Column(name = "delai_alerte_dlc")
    private Integer delaiAlerteDlc;

    @ManyToOne
    @JoinColumn(name = "id_unite", nullable = false)
    private Unite unite;

    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL)
    private List<Stock> stocks;

    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL)
    private List<Lot> lots;

    @PrePersist
    public void prePersist() {
        if (gestionLot == null) {
            gestionLot = false;
        }
        if (gestionDlc == null) {
            gestionDlc = false;
        }
        if (methodeSortie == null) {
            methodeSortie = MethodeSortie.FIFO;
        }
        if (delaiAlerteDlc == null) {
            delaiAlerteDlc = 30;
        }
    }
}
