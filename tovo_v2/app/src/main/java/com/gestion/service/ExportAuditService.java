package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service d'export pour l'audit et la traçabilité
 * Permet l'export CSV des mouvements de stock, réservations, transferts, etc.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ExportAuditService {

    private final MvtStockRepository mvtStockRepository;
    private final ReservationStockRepository reservationStockRepository;
    private final TransfertStockRepository transfertStockRepository;
    private final LotRepository lotRepository;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String CSV_SEPARATOR = ";";

    /**
     * Export des mouvements de stock en CSV
     */
    public byte[] exportMouvementsCSV(Long produitId, Long lotId, Long typeId, 
                                       Long utilisateurId, LocalDate startDate, LocalDate endDate) {
        List<MvtStock> mouvements;
        
        // Gérer les différentes combinaisons de dates pour éviter l'erreur PostgreSQL
        if (startDate != null && endDate != null) {
            mouvements = mvtStockRepository.searchMouvementsAvecDates(produitId, lotId, typeId, utilisateurId, startDate, endDate);
        } else if (startDate != null) {
            mouvements = mvtStockRepository.searchMouvementsAvecDateDebut(produitId, lotId, typeId, utilisateurId, startDate);
        } else if (endDate != null) {
            mouvements = mvtStockRepository.searchMouvementsAvecDateFin(produitId, lotId, typeId, utilisateurId, endDate);
        } else {
            mouvements = mvtStockRepository.searchMouvementsSansDates(produitId, lotId, typeId, utilisateurId);
        }
        
        if (mouvements.isEmpty()) {
            mouvements = mvtStockRepository.findAllByOrderByDateCreationDesc();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            // BOM pour Excel
            writer.write('\ufeff');
            
            // En-tête
            writer.println(String.join(CSV_SEPARATOR, 
                "Reference",
                "Date",
                "Date/Heure",
                "Type",
                "Produit",
                "Code Lot",
                "Quantite",
                "Prix Unitaire",
                "Valeur",
                "Methode Sortie",
                "Emplacement Source",
                "Emplacement Destination",
                "Motif",
                "Document Reference",
                "Utilisateur"
            ));

            // Données
            for (MvtStock mvt : mouvements) {
                writer.println(String.join(CSV_SEPARATOR,
                    escapeCsv(mvt.getReference()),
                    mvt.getDateCreation() != null ? mvt.getDateCreation().format(DATE_FORMAT) : "",
                    mvt.getDateHeureCreation() != null ? mvt.getDateHeureCreation().format(DATETIME_FORMAT) : "",
                    mvt.getMvtStockType() != null ? escapeCsv(mvt.getMvtStockType().getLibelle()) : "",
                    mvt.getStock() != null && mvt.getStock().getProduit() != null ? 
                            escapeCsv(mvt.getStock().getProduit().getLibelle()) : "",
                    mvt.getStock() != null ? escapeCsv(mvt.getStock().getCodeLot()) : "",
                    mvt.getQuantite() != null ? mvt.getQuantite().toString() : "0",
                    mvt.getPrixUnitaire() != null ? mvt.getPrixUnitaire().toString() : "",
                    mvt.getValeurMouvement() != null ? mvt.getValeurMouvement().toString() : "",
                    mvt.getMethodeSortie() != null ? mvt.getMethodeSortie().name() : "",
                    mvt.getEmplacementSource() != null ? escapeCsv(mvt.getEmplacementSource().getCode()) : "",
                    mvt.getEmplacementDestination() != null ? escapeCsv(mvt.getEmplacementDestination().getCode()) : "",
                    escapeCsv(mvt.getMotif()),
                    escapeCsv(mvt.getDocumentReference()),
                    mvt.getUtilisateur() != null ? escapeCsv(mvt.getUtilisateur().getNom()) : ""
                ));
            }

            writer.flush();
        }

        log.info("Export audit mouvements: {} enregistrements", mouvements.size());
        return baos.toByteArray();
    }

    /**
     * Export des réservations en CSV (simplifié - structure de table minimale)
     */
    public byte[] exportReservationsCSV() {
        List<ReservationStock> reservations = reservationStockRepository.findAllByOrderByDateCreationDesc();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            
            writer.println(String.join(CSV_SEPARATOR, 
                "ID",
                "Date Creation",
                "Est Actif",
                "ID Facture Proforma",
                "ID Mouvement Stock"
            ));

            for (ReservationStock res : reservations) {
                writer.println(String.join(CSV_SEPARATOR,
                    res.getId() != null ? res.getId().toString() : "",
                    res.getDateCreation() != null ? res.getDateCreation().format(DATE_FORMAT) : "",
                    res.getEstActif() != null ? res.getEstActif().toString() : "false",
                    res.getFactureProforma() != null ? res.getFactureProforma().getId().toString() : "",
                    res.getMvtStock() != null ? res.getMvtStock().getId().toString() : ""
                ));
            }

            writer.flush();
        }

        log.info("Export audit reservations: {} enregistrements", reservations.size());
        return baos.toByteArray();
    }

    /**
     * Export des transferts en CSV
     */
    public byte[] exportTransfertsCSV() {
        List<TransfertStock> transferts = transfertStockRepository.findAllByOrderByDateTransfertDesc();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            
            writer.println(String.join(CSV_SEPARATOR, 
                "Reference",
                "Date Transfert",
                "Produit",
                "Code Lot",
                "Quantite",
                "Emplacement Source",
                "Depot Source",
                "Emplacement Destination",
                "Depot Destination",
                "Statut",
                "Motif",
                "Utilisateur"
            ));

            for (TransfertStock trf : transferts) {
                writer.println(String.join(CSV_SEPARATOR,
                    escapeCsv(trf.getReference()),
                    trf.getDateTransfert() != null ? trf.getDateTransfert().format(DATETIME_FORMAT) : "",
                    trf.getStock() != null && trf.getStock().getProduit() != null ? 
                            escapeCsv(trf.getStock().getProduit().getLibelle()) : "",
                    trf.getStock() != null ? escapeCsv(trf.getStock().getCodeLot()) : "",
                    trf.getQuantite() != null ? trf.getQuantite().toString() : "0",
                    trf.getEmplacementSource() != null ? escapeCsv(trf.getEmplacementSource().getCode()) : "",
                    trf.getEmplacementSource() != null && trf.getEmplacementSource().getDepot() != null ? 
                            escapeCsv(trf.getEmplacementSource().getDepot().getNom()) : "",
                    trf.getEmplacementDestination() != null ? escapeCsv(trf.getEmplacementDestination().getCode()) : "",
                    trf.getEmplacementDestination() != null && trf.getEmplacementDestination().getDepot() != null ? 
                            escapeCsv(trf.getEmplacementDestination().getDepot().getNom()) : "",
                    escapeCsv(trf.getStatut()),
                    escapeCsv(trf.getMotif()),
                    trf.getUtilisateur() != null ? escapeCsv(trf.getUtilisateur().getNom()) : ""
                ));
            }

            writer.flush();
        }

        log.info("Export audit transferts: {} enregistrements", transferts.size());
        return baos.toByteArray();
    }

    /**
     * Export des lots en CSV
     */
    public byte[] exportLotsCSV() {
        List<Lot> lots = lotRepository.findAll();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            
            writer.println(String.join(CSV_SEPARATOR, 
                "Numero Lot",
                "Produit",
                "Date Reception",
                "Date DLC",
                "Date DLUO",
                "Date Fabrication",
                "Est Bloque",
                "Motif Blocage",
                "Date Blocage",
                "Date Creation",
                "Utilisateur"
            ));

            for (Lot lot : lots) {
                writer.println(String.join(CSV_SEPARATOR,
                    escapeCsv(lot.getCodeLot()),
                    lot.getProduit() != null ? escapeCsv(lot.getProduit().getLibelle()) : "",
                    lot.getDateReception() != null ? lot.getDateReception().format(DATE_FORMAT) : "",
                    lot.getDateDlc() != null ? lot.getDateDlc().format(DATE_FORMAT) : "",
                    lot.getDateDluo() != null ? lot.getDateDluo().format(DATE_FORMAT) : "",
                    lot.getDateFabrication() != null ? lot.getDateFabrication().format(DATE_FORMAT) : "",
                    lot.getEstBloque() != null && lot.getEstBloque() ? "Oui" : "Non",
                    escapeCsv(lot.getMotifBlocage()),
                    lot.getDateBlocage() != null ? lot.getDateBlocage().format(DATE_FORMAT) : "",
                    lot.getDateCreation() != null ? lot.getDateCreation().format(DATETIME_FORMAT) : "",
                    lot.getUtilisateur() != null ? escapeCsv(lot.getUtilisateur().getNom()) : ""
                ));
            }

            writer.flush();
        }

        log.info("Export audit lots: {} enregistrements", lots.size());
        return baos.toByteArray();
    }

    /**
     * Export complet de l'audit (tous les mouvements du stock)
     */
    public byte[] exportAuditCompletCSV(LocalDate startDate, LocalDate endDate) {
        List<MvtStock> mouvements;
        if (startDate != null && endDate != null) {
            mouvements = mvtStockRepository.findByDateCreationBetween(startDate, endDate);
        } else {
            mouvements = mvtStockRepository.findAllByOrderByDateCreationDesc();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            
            // En-tête détaillé pour audit complet
            writer.println(String.join(CSV_SEPARATOR, 
                "ID Mouvement",
                "Reference",
                "Date",
                "Heure",
                "Type Mouvement",
                "ID Produit",
                "Code Produit",
                "Libelle Produit",
                "ID Stock",
                "Code Lot",
                "Quantite",
                "Signe",
                "Prix Unitaire",
                "Valeur Mouvement",
                "Methode Valorisation",
                "ID Emplacement Source",
                "Code Emplacement Source",
                "Depot Source",
                "ID Emplacement Dest",
                "Code Emplacement Dest",
                "Depot Destination",
                "Motif",
                "Document Reference",
                "ID Utilisateur",
                "Nom Utilisateur",
                "Email Utilisateur"
            ));

            for (MvtStock mvt : mouvements) {
                String signe = "";
                if (mvt.getMvtStockType() != null) {
                    String type = mvt.getMvtStockType().getLibelle().toLowerCase();
                    if (type.contains("entree")) signe = "+";
                    else if (type.contains("sortie")) signe = "-";
                }

                writer.println(String.join(CSV_SEPARATOR,
                    mvt.getId() != null ? mvt.getId().toString() : "",
                    escapeCsv(mvt.getReference()),
                    mvt.getDateCreation() != null ? mvt.getDateCreation().format(DATE_FORMAT) : "",
                    mvt.getDateHeureCreation() != null ? mvt.getDateHeureCreation().toLocalTime().toString() : "",
                    mvt.getMvtStockType() != null ? escapeCsv(mvt.getMvtStockType().getLibelle()) : "",
                    mvt.getStock() != null && mvt.getStock().getProduit() != null ? 
                            mvt.getStock().getProduit().getId().toString() : "",
                    mvt.getStock() != null && mvt.getStock().getProduit() != null ? 
                            escapeCsv(mvt.getStock().getProduit().getCode()) : "",
                    mvt.getStock() != null && mvt.getStock().getProduit() != null ? 
                            escapeCsv(mvt.getStock().getProduit().getLibelle()) : "",
                    mvt.getStock() != null ? mvt.getStock().getId().toString() : "",
                    mvt.getStock() != null ? escapeCsv(mvt.getStock().getCodeLot()) : "",
                    mvt.getQuantite() != null ? String.valueOf(Math.abs(mvt.getQuantite())) : "0",
                    signe,
                    mvt.getPrixUnitaire() != null ? mvt.getPrixUnitaire().toString() : "",
                    mvt.getValeurMouvement() != null ? mvt.getValeurMouvement().toString() : "",
                    mvt.getMethodeSortie() != null ? mvt.getMethodeSortie().name() : "",
                    mvt.getEmplacementSource() != null ? mvt.getEmplacementSource().getId().toString() : "",
                    mvt.getEmplacementSource() != null ? escapeCsv(mvt.getEmplacementSource().getCode()) : "",
                    mvt.getEmplacementSource() != null && mvt.getEmplacementSource().getDepot() != null ? 
                            escapeCsv(mvt.getEmplacementSource().getDepot().getNom()) : "",
                    mvt.getEmplacementDestination() != null ? mvt.getEmplacementDestination().getId().toString() : "",
                    mvt.getEmplacementDestination() != null ? escapeCsv(mvt.getEmplacementDestination().getCode()) : "",
                    mvt.getEmplacementDestination() != null && mvt.getEmplacementDestination().getDepot() != null ? 
                            escapeCsv(mvt.getEmplacementDestination().getDepot().getNom()) : "",
                    escapeCsv(mvt.getMotif()),
                    escapeCsv(mvt.getDocumentReference()),
                    mvt.getUtilisateur() != null ? mvt.getUtilisateur().getId().toString() : "",
                    mvt.getUtilisateur() != null ? escapeCsv(mvt.getUtilisateur().getNom()) : "",
                    mvt.getUtilisateur() != null ? escapeCsv(mvt.getUtilisateur().getEmail()) : ""
                ));
            }

            writer.flush();
        }

        log.info("Export audit complet: {} enregistrements (du {} au {})", 
                 mouvements.size(), startDate, endDate);
        return baos.toByteArray();
    }

    /**
     * Échappe les valeurs CSV pour éviter les problèmes avec les séparateurs et guillemets
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        // Si la valeur contient un séparateur, des guillemets ou des retours à la ligne
        if (value.contains(CSV_SEPARATOR) || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
