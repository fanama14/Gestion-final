package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfert_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransfertStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transfert")
    private Long id;

    @Column(name = "reference", length = 50, unique = true)
    private String reference;

    @Column(name = "quantite")
    private Integer quantite;

    @Column(name = "date_transfert")
    private LocalDateTime dateTransfert;

    @Column(name = "motif", length = 255)
    private String motif;

    @Column(name = "statut", length = 20)
    private String statut; // EN_COURS, VALIDE, ANNULE

    @ManyToOne
    @JoinColumn(name = "id_stock", nullable = false)
    private Stock stock;

    @ManyToOne
    @JoinColumn(name = "id_emplacement_source", nullable = false)
    private Emplacement emplacementSource;

    @ManyToOne
    @JoinColumn(name = "id_emplacement_destination", nullable = false)
    private Emplacement emplacementDestination;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_mvt_stock_sortie")
    private MvtStock mvtStockSortie;

    @ManyToOne
    @JoinColumn(name = "id_mvt_stock_entree")
    private MvtStock mvtStockEntree;

    @PrePersist
    public void prePersist() {
        if (dateTransfert == null) {
            dateTransfert = LocalDateTime.now();
        }
        if (statut == null) {
            statut = "EN_COURS";
        }
    }
}
