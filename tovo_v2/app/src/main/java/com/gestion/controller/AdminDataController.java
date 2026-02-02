package com.gestion.controller;

import com.gestion.service.DataInitializationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminDataController {

    private final DataInitializationService dataInitializationService;

    /**
     * Génère toutes les données de test
     * POST /api/admin/generate-data
     */
    @PostMapping("/generate-data")
    public ResponseEntity<?> generateAllData() {
        log.info("Requête reçue: Génération de toutes les données");
        
        try {
            dataInitializationService.initializeAllData();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Toutes les données ont été générées avec succès",
                    "total", "~448 enregistrements"
            ));
        } catch (Exception e) {
            log.error("Erreur lors de la génération des données", e);
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur: " + e.getMessage()
            ));
        }
    }

    /**
     * Génère des données pour une table spécifique
     * POST /api/admin/generate-data?table=produits&count=50
     */
    @PostMapping("/generate-data/specific")
    public ResponseEntity<?> generateSpecificData(
            @RequestParam String table,
            @RequestParam(defaultValue = "10") int count
    ) {
        log.info("Requête reçue: Génération de {} pour table '{}'", count, table);

        try {
            dataInitializationService.generateSpecificTable(table, count);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", count + " enregistrements générés pour " + table,
                    "table", table,
                    "count", count
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("Erreur lors de la génération des données pour " + table, e);
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur: " + e.getMessage()
            ));
        }
    }

    /**
     * Endpoint de santé pour vérifier que l'API admin est accessible
     * GET /api/admin/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "message", "Admin API is running",
                "timestamp", System.currentTimeMillis()
        ));
    }
}
