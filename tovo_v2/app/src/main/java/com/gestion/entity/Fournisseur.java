package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "fournisseur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fournisseur")
    private Long id;

    @Column(name = "libelle", length = 150)
    private String libelle;

    @OneToMany(mappedBy = "fournisseur", cascade = CascadeType.ALL)
    private List<FournisseurArticlePrix> articlesPrix;

    @OneToMany(mappedBy = "fournisseur", cascade = CascadeType.ALL)
    private List<BonCommande> bonCommandes;
}
