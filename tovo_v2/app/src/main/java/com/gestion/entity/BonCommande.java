package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "bon_commande")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon_commande")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "statut")
    private Integer statut;

    @Column(name = "montant", precision = 15, scale = 2)
    private BigDecimal montant;

    @ManyToOne
    @JoinColumn(name = "id_demande_achat", nullable = false)
    private DemandeAchat demandeAchat;

    @ManyToOne
    @JoinColumn(name = "id_fournisseur")
    private Fournisseur fournisseur;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_bon_commande_parent")
    private BonCommande bonCommandeParent;

    @OneToMany(mappedBy = "bonCommandeParent")
    private List<BonCommande> bonCommandesCorrectifs;

    @OneToMany(mappedBy = "bonCommande", cascade = CascadeType.ALL)
    private List<BonCommandeHistorique> historiques;

    @OneToMany(mappedBy = "bonCommande", cascade = CascadeType.ALL)
    private List<BonReception> bonReceptions;

    // Méthode helper pour vérifier si c'est un BC correctif
    public boolean isCorrectif() {
        return bonCommandeParent != null;
    }

    public String getStatutLibelle() {
        if (statut == null) {
            return "Non défini";
        }
        return switch (statut) {
            case 0 -> "Brouillon";
            case 1 -> "Envoyée";
            case 2 -> "Confirmée";
            case 3 -> "Livrée";
            case 4 -> "Annulée";
            default -> "Inconnu";
        };
    }
}
