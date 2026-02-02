package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "client")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_client")
    private Long id;

    @Column(name = "nom", length = 150)
    private String nom;

    @Column(name = "prenom", length = 150)
    private String prenom;

    @Column(name = "telephone", length = 50)
    private String telephone;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    private List<FactureProforma> facturesProforma;

    public String getNomComplet() {
        return nom + " " + prenom;
    }
}
