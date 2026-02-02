package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "utilisateur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilisateur")
    private Long id;

    @Column(name = "nom", length = 150)
    private String nom;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "mot_de_passe", length = 255)
    private String motDePasse;

    @Column(name = "est_actif")
    private Boolean estActif;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @ToString.Exclude
    private List<UtilisateurRole> utilisateurRoles;

    /**
     * Récupère la liste des rôles de cet utilisateur
     * @return List de Role
     */
    public List<Role> getRoles() {
        if (utilisateurRoles == null) {
            return List.of();
        }
        return utilisateurRoles.stream()
                .map(UtilisateurRole::getRole)
                .collect(Collectors.toList());
    }
}
