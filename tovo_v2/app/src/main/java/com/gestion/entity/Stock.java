package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import java.util.List;

@Entity
@Table(name = "stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock")
    private Long id;

    @Column(name = "date_creation")
    @CreationTimestamp
    private LocalDateTime dateCreation;

    @Column(name = "code_lot", length = 50)
    private String codeLot;

    @Column(name = "date_dlc")
    private LocalDate dateDlc;

    @Column(name = "date_dluo")
    private LocalDate dateDluo;

    @Column(name = "quantiter")
    private Integer quantite;

    @Column(name = "quantite_reservee")
    private Integer quantiteReservee;

    @Column(name = "prix_unitaire", precision = 15, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(name = "valeur_stock", precision = 15, scale = 2)
    private BigDecimal valeurStock;

    @Column(name = "statut", length = 20)
    private String statut; // DISPONIBLE, RESERVE, BLOQUE, EXPIRE

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @ManyToOne
    @JoinColumn(name = "id_produit", nullable = false)
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "id_lot")
    private Lot lot;

    @ManyToOne
    @JoinColumn(name = "id_emplacement")
    private Emplacement emplacement;

    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL)
    private List<MvtStock> mouvementsStock;

    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL)
    private List<EmplacementStock> emplacementStocks;

    // Note: reservations supprimé car reservation_stock n'a plus de FK vers stock

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (quantiteReservee == null) {
            quantiteReservee = 0;
        }
        if (statut == null) {
            statut = "DISPONIBLE";
        }
        calculerValeurStock();
    }

    @PreUpdate
    public void preUpdate() {
        dateModification = LocalDateTime.now();
        calculerValeurStock();
    }

    public void calculerValeurStock() {
        if (prixUnitaire != null && quantite != null) {
            valeurStock = prixUnitaire.multiply(BigDecimal.valueOf(quantite));
        }
    }

    public Integer getQuantiteDisponible() {
        int qte = quantite != null ? quantite : 0;
        int qteRes = quantiteReservee != null ? quantiteReservee : 0;
        return qte - qteRes;
    }

    public boolean isExpire() {
        if (dateDlc != null) {
            return dateDlc.isBefore(LocalDate.now());
        }
        return false;
    }

    public boolean isDisponible() {
        return "DISPONIBLE".equals(statut) && getQuantiteDisponible() > 0;
    }
}
