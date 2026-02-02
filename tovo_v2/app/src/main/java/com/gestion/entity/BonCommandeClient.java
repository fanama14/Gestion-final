package com.gestion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "bon_commande_client")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonCommandeClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon_commande_client")
    private Long id;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    @Column(name = "statut")
    private Integer statut;

    @ManyToOne
    @JoinColumn(name = "id_facture_proforma", nullable = false)
    private FactureProforma factureProforma;

    public String getStatutLibelle() {
        return switch (statut) {
            case 0 -> "Brouillon";
            case 1 -> "Confirmée";
            case 2 -> "Livrée";
            case 3 -> "Annulée";
            default -> "Inconnu";
        };
    }
}