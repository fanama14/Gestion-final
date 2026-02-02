package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import com.gestion.entity.DevisStatut;
import java.util.List;

@Entity
@Table(name = "facture_proforma")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureProforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture_proforma")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "nom_client", length = 150)
    private String nomClient;

    @ManyToOne
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = true)
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "factureProforma", cascade = CascadeType.ALL)
    private List<FactureProformaFille> lignes;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut")
    private DevisStatut statut = DevisStatut.BROUILLON;

    @Column(name = "statut_date")
    private LocalDate statutDate;

    public BigDecimal getMontantTotal() {
        if (lignes == null) return BigDecimal.ZERO;
        return lignes.stream()
                .map(l -> l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
