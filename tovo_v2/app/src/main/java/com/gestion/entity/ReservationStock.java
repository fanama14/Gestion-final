package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reservation_stock")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "est_actif")
    private Boolean estActif;

    @ManyToOne
    @JoinColumn(name = "id_facture_proforma", nullable = false)
    private FactureProforma factureProforma;

    @ManyToOne
    @JoinColumn(name = "id_mvt_stock", nullable = false)
    private MvtStock mvtStock;

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDate.now();
        }
        if (estActif == null) {
            estActif = true;
        }
    }
}