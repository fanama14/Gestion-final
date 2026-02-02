package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "demande_achat_fille")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"demandeAchat"})
@ToString(exclude = {"demandeAchat"})
public class DemandeAchatFille {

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
}
