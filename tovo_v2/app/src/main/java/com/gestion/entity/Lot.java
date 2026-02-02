package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "lot")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lot")
    private Long id;

    @Column(name = "code_lot", length = 50, unique = true, nullable = false)
    private String codeLot;

    @Column(name = "numero_lot_fournisseur", length = 50)
    private String numeroLotFournisseur;

    @Column(name = "date_reception")
    private LocalDate dateReception;

    @Column(name = "date_dlc")
    private LocalDate dateDlc;

    @Column(name = "date_dluo")
    private LocalDate dateDluo;

    @Column(name = "date_fabrication")
    private LocalDate dateFabrication;

    @Column(name = "origine", length = 100)
    private String origine;

    @Column(name = "certificat", length = 100)
    private String certificat;

    @Column(name = "est_bloque")
    private Boolean estBloque;

    @Column(name = "motif_blocage", length = 255)
    private String motifBlocage;

    @Column(name = "date_blocage")
    private LocalDate dateBlocage;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @ManyToOne
    @JoinColumn(name = "id_produit", nullable = false)
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "id_fournisseur")
    private Fournisseur fournisseur;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "lot", cascade = CascadeType.ALL)
    private List<Stock> stocks;

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (estBloque == null) {
            estBloque = false;
        }
    }

    public boolean isExpire() {
        if (dateDlc != null) {
            return dateDlc.isBefore(LocalDate.now());
        }
        return false;
    }

    public boolean isProcheDlc(int joursAvant) {
        if (dateDlc != null) {
            return dateDlc.minusDays(joursAvant).isBefore(LocalDate.now()) && !isExpire();
        }
        return false;
    }
}
