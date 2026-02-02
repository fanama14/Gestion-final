package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "depot")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Depot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_depot")
    private Long id;

    @Column(name = "code", length = 20)
    private String code;

    @Column(name = "nom", length = 50)
    private String nom;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "est_actif")
    private Boolean estActif;

    @Column(name = "est_principal")
    private Boolean estPrincipal;

    @ManyToOne
    @JoinColumn(name = "id_site")
    private Site site;

    @OneToMany(mappedBy = "depot", cascade = CascadeType.ALL)
    private List<Emplacement> emplacements;

    @PrePersist
    public void prePersist() {
        if (estActif == null) {
            estActif = true;
        }
        if (estPrincipal == null) {
            estPrincipal = false;
        }
    }
}
