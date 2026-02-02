package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bon_reception")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonReception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon_de_reception")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "statut", length = 50)
    private String statut;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "date_annulation")
    private LocalDateTime dateAnnulation;

    @Column(name = "commentaire_litige", columnDefinition = "TEXT")
    private String commentaireLitige;

    @Column(name = "raison_annulation", columnDefinition = "TEXT")
    private String raisonAnnulation;

    @ManyToOne
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur_validation")
    private Utilisateur utilisateurValidation;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur_annulation")
    private Utilisateur utilisateurAnnulation;

    @OneToMany(mappedBy = "bonReception", cascade = CascadeType.ALL)
    private List<BonReceptionDetail> details;

    @OneToMany(mappedBy = "bonReception", cascade = CascadeType.ALL)
    @OrderBy("dateAction DESC")
    private List<BonReceptionHistorique> historique;

    // Méthodes helper pour les statuts
    public boolean isEnAttente() {
        return "En attente".equals(this.statut);
    }

    public boolean isPrepare() {
        return "Préparé".equals(this.statut);
    }

    public boolean isConteste() {
        return "Contesté".equals(this.statut);
    }

    public boolean isValide() {
        return "Validé".equals(this.statut);
    }

    public boolean isAnnule() {
        return "Annulé".equals(this.statut);
    }
}
