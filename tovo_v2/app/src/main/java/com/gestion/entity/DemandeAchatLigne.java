package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "demande_achat_fille")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"demandeAchat"})
@ToString(exclude = {"demandeAchat"})
public class DemandeAchatLigne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_demande_achat_fille")
    private Long id;

    @Column(name = "quantiter")
    private Integer quantite;

    @ManyToOne
    @JoinColumn(name = "id_arcticle", nullable = false)
    private Article article;

    @ManyToOne
    @JoinColumn(name = "id_demande_achat", nullable = false)
    private DemandeAchat demandeAchat;

    /**
     * Calcule le montant total de cette ligne pour un fournisseur donné
     */
    public BigDecimal calculerMontant(Fournisseur fournisseur) {
        if (quantite == null || quantite <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Récupérer le prix depuis l'article pour ce fournisseur
        BigDecimal prixUnitaire = article.getPrixPourFournisseur(fournisseur);
        
        if (prixUnitaire == null) {
            return BigDecimal.ZERO;
        }
        
        return prixUnitaire.multiply(new BigDecimal(quantite));
    }
}
