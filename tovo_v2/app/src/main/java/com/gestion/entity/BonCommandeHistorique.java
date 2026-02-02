package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "bon_commande_historique")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonCommandeHistorique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon_commande_historique")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "statut")
    private Integer statut;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;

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
