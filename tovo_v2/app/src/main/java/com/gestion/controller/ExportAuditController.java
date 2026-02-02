package com.gestion.controller;

import com.gestion.service.ExportAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Contrôleur pour l'export audit et traçabilité
 * Permet d'exporter les données de mouvements, réservations, transferts, lots en CSV
 */
@Controller
@RequestMapping("/export")
@RequiredArgsConstructor
public class ExportAuditController {

    private final ExportAuditService exportAuditService;
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Page principale d'export
     */
    @GetMapping
    public String exportPage(Model model) {
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("monthAgo", LocalDate.now().minusMonths(1));
        return "export/index";
    }

    /**
     * Export des mouvements de stock en CSV
     */
    @GetMapping("/mouvements")
    public ResponseEntity<byte[]> exportMouvements(
            @RequestParam(required = false) Long produitId,
            @RequestParam(required = false) Long lotId,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) Long utilisateurId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        byte[] csvContent = exportAuditService.exportMouvementsCSV(
                produitId, lotId, typeId, utilisateurId, startDate, endDate);
        
        String filename = "mouvements_stock_" + LocalDate.now().format(FILE_DATE_FORMAT) + ".csv";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvContent);
    }

    /**
     * Export des réservations en CSV
     */
    @GetMapping("/reservations")
    public ResponseEntity<byte[]> exportReservations() {
        byte[] csvContent = exportAuditService.exportReservationsCSV();
        
        String filename = "reservations_" + LocalDate.now().format(FILE_DATE_FORMAT) + ".csv";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvContent);
    }

    /**
     * Export des transferts en CSV
     */
    @GetMapping("/transferts")
    public ResponseEntity<byte[]> exportTransferts() {
        byte[] csvContent = exportAuditService.exportTransfertsCSV();
        
        String filename = "transferts_" + LocalDate.now().format(FILE_DATE_FORMAT) + ".csv";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvContent);
    }

    /**
     * Export des lots en CSV
     */
    @GetMapping("/lots")
    public ResponseEntity<byte[]> exportLots() {
        byte[] csvContent = exportAuditService.exportLotsCSV();
        
        String filename = "lots_" + LocalDate.now().format(FILE_DATE_FORMAT) + ".csv";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvContent);
    }

    /**
     * Export audit complet (mouvements détaillés)
     */
    @GetMapping("/audit")
    public ResponseEntity<byte[]> exportAuditComplet(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        byte[] csvContent = exportAuditService.exportAuditCompletCSV(startDate, endDate);
        
        String dateRange = "";
        if (startDate != null && endDate != null) {
            dateRange = "_" + startDate.format(FILE_DATE_FORMAT) + "_" + endDate.format(FILE_DATE_FORMAT);
        }
        String filename = "audit_complet" + dateRange + "_" + LocalDate.now().format(FILE_DATE_FORMAT) + ".csv";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvContent);
    }
}
