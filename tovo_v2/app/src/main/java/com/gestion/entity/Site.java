package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "site")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_site")
    private Long id;

    @Column(name = "libelle", length = 50)
    private String libelle;

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<Depot> depots;
}
