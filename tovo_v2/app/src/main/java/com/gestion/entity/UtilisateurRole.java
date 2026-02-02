package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "utilisateur_role")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilisateur_role")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    @ToString.Exclude
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_role", nullable = false)
    private Role role;
}
