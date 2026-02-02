package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "role")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_role")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;

    @Column(name = "valeur")
    private Integer valeur;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL)
    private List<UtilisateurRole> utilisateurRoles;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL)
    private List<RoleDroit> roleDroits;
}
