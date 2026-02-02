package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bon_reception_detail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonReceptionDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon_reception_detail")
    private Long id;

    @Column(name = "quantiter")
    private Integer quantite;

    @Column(name = "quantite_commandee")
    private Integer quantiteCommandee;

    @Column(name = "quantite_recue")
    private Integer quantiteRecue;

    @ManyToOne
    @JoinColumn(name = "id_arcticle", nullable = false)
    private Article article;

    @ManyToOne
    @JoinColumn(name = "id_bon_de_reception", nullable = false)
    private BonReception bonReception;

    // Méthodes helper pour les écarts
    public Integer getEcart() {
        if (quantiteRecue == null || quantiteCommandee == null) {
            return null;
        }
        return quantiteRecue - quantiteCommandee;
    }

    public boolean hasEcart() {
        Integer ecart = getEcart();
        return ecart != null && ecart != 0;
    }
}
