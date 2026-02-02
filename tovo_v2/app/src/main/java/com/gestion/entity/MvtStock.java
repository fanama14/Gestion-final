package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mvt_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MvtStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mvt_stock")
    private Long id;

    @Column(name = "reference", length = 50)
    private String reference;

    @Column(name = "quantiter")
    private Integer quantite;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "date_heure_creation")
    private LocalDateTime dateHeureCreation;

    @Column(name = "motif", length = 255)
    private String motif;

    @Column(name = "document_reference", length = 100)
    private String documentReference;

    @Column(name = "prix_unitaire", precision = 15, scale = 4)
    private BigDecimal prixUnitaire;

    @Column(name = "valeur_mouvement", precision = 15, scale = 2)
    private BigDecimal valeurMouvement;

    @Enumerated(EnumType.STRING)
    @Column(name = "methode_sortie", length = 10)
    private MethodeSortie methodeSortie;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_valeur_sortie", length = 15)
    private TypeValeurSortie typeValeurSortie;

    @ManyToOne
    @JoinColumn(name = "id_mvt_stock_type", nullable = false)
    private MvtStockType mvtStockType;

    @ManyToOne
    @JoinColumn(name = "id_stock", nullable = false)
    private Stock stock;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_emplacement_source")
    private Emplacement emplacementSource;

    @ManyToOne
    @JoinColumn(name = "id_emplacement_destination")
    private Emplacement emplacementDestination;

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDate.now();
        }
        if (dateHeureCreation == null) {
            dateHeureCreation = LocalDateTime.now();
        }
    }
}
