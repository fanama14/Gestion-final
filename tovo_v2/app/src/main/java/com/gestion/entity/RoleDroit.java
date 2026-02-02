package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "role_droit")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDroit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_role_droit")
    private Long id;

    @Column(name = "table_name", length = 150)
    private String tableName;

    @Column(name = "action", length = 50)
    private String action;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "est_actif")
    private Boolean estActif;

    @ManyToOne
    @JoinColumn(name = "id_role", nullable = false)
    private Role role;
}
