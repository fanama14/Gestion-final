package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ecart_inventaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcartInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ecart_inventaire")
    private Long id;

    @Column(name = "ecart")
    private Integer ecart;

    @Column(name = "valeur_ecart", precision = 15, scale = 2)
    private BigDecimal valeurEcart;

    @Column(name = "date_detection")
    private LocalDate dateDetection;

    @Column(name = "justification", length = 255)
    private String justification;

    @ManyToOne
    @JoinColumn(name = "id_statut_ecart", nullable = false)
    private StatutEcart statut;

    @OneToOne
    @JoinColumn(name = "id_comptage_inventaire", nullable = false)
    private ComptageInventaire comptage;

    @OneToOne(mappedBy = "ecart", cascade = CascadeType.ALL)
    private AjustementStock ajustement;
}
