package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "emplacement")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emplacement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_emplacement")
    private Long id;

    @Column(name = "code", length = 50)
    private String code;

    @Column(name = "libelle", length = 100)
    private String libelle;

    @Column(name = "type_emplacement", length = 30)
    private String typeEmplacement; // STOCKAGE, RECEPTION, EXPEDITION, QUARANTAINE

    @Column(name = "capacite_max")
    private Integer capaciteMax;

    @Column(name = "est_actif")
    private Boolean estActif;

    @Column(name = "allee", length = 10)
    private String allee;

    @Column(name = "rangee", length = 10)
    private String rangee;

    @Column(name = "niveau", length = 10)
    private String niveau;

    @ManyToOne
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    @OneToMany(mappedBy = "emplacement", cascade = CascadeType.ALL)
    private List<EmplacementStock> emplacementStocks;

    @OneToMany(mappedBy = "emplacement", cascade = CascadeType.ALL)
    private List<Stock> stocks;

    @PrePersist
    public void prePersist() {
        if (estActif == null) {
            estActif = true;
        }
        if (typeEmplacement == null) {
            typeEmplacement = "STOCKAGE";
        }
    }

    public String getCodeComplet() {
        StringBuilder sb = new StringBuilder();
        if (allee != null) sb.append(allee);
        if (rangee != null) sb.append("-").append(rangee);
        if (niveau != null) sb.append("-").append(niveau);
        return sb.length() > 0 ? sb.toString() : code;
    }
}
