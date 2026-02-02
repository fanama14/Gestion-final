package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "arcticle")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_arcticle")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL)
    private List<FournisseurArticlePrix> fournisseursPrix;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL)
    private List<DemandeAchatLigne> lignesDemandeAchat;

    /**
     * Récupère le prix unitaire de l'article pour un fournisseur donné
     * Retourne le prix actif le plus récent
     */
    public BigDecimal getPrixPourFournisseur(Fournisseur fournisseur) {
        if (fournisseursPrix == null || fournisseur == null) {
            return BigDecimal.ZERO;
        }

        return fournisseursPrix.stream()
                .filter(prix -> prix.getEstActif() != null && prix.getEstActif())
                .filter(prix -> prix.getFournisseur().getId().equals(fournisseur.getId()))
                .map(FournisseurArticlePrix::getMontant)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }
}
