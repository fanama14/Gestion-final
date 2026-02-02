package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demande_achat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"lignes", "historiques", "bonCommandes"})
@ToString(exclude = {"lignes", "historiques", "bonCommandes"})
public class DemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_demande_achat")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "statut")
    private Integer statut;

    @ManyToOne
    @JoinColumn(name = "id_urgence")
    private UrgenceDemande urgence;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "demandeAchat", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DemandeAchatLigne> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "demandeAchat", cascade = CascadeType.ALL)
    private List<DemandeAchatHistorique> historiques;

    @OneToMany(mappedBy = "demandeAchat", cascade = CascadeType.ALL)
    private List<BonCommande> bonCommandes;

    public String getStatutLibelle() {
        if (statut == null) {
            return "Brouillon";
        }
        return switch (statut) {
            case 0 -> "Brouillon";
            case 1 -> "En attente";
            case 2 -> "Validée";
            case 3 -> "Rejetée";
            case 4 -> "Commandée";
            default -> "Inconnu";
        };
    }

    /**
     * Calcule le montant total de la demande pour un fournisseur donné
     */
    public BigDecimal calculerMontantTotal(Fournisseur fournisseur) {
        if (lignes == null || lignes.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return lignes.stream()
                .map(ligne -> ligne.calculerMontant(fournisseur))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
