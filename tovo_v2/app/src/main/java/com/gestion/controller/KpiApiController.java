package com.gestion.controller;

import com.gestion.dto.kpi.*;
import com.gestion.service.KpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * REST API pour les données KPI (utilisé par Chart.js en AJAX)
 */
@RestController
@RequestMapping("/api/kpi")
@RequiredArgsConstructor
public class KpiApiController {

    private final KpiService kpiService;

    // ===============================
    // APIs Chiffre d'Affaires
    // ===============================

    @GetMapping("/ca/mois")
    public ResponseEntity<List<ChiffreAffairesDTO>> getChiffreAffairesParMois(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getChiffreAffairesParMois(mois));
    }

    @GetMapping("/ca/client")
    public ResponseEntity<List<ChiffreAffairesDTO>> getChiffreAffairesParClient(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getChiffreAffairesParClient(mois));
    }

    // ===============================
    // APIs Marge Brute
    // ===============================

    @GetMapping("/marge/globale")
    public ResponseEntity<MargeBruteDTO> getMargeBruteGlobale(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getMargeBruteGlobale(mois));
    }

    @GetMapping("/marge/produit")
    public ResponseEntity<List<MargeBruteDTO>> getMargeParProduit(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getMargesBruteParProduit(mois));
    }

    @GetMapping("/marge/variation")
    public ResponseEntity<List<VariationMargeDTO>> getVariationMarge(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getVariationMargeParMois(mois));
    }

    // ===============================
    // APIs Stock
    // ===============================

    @GetMapping("/stock/valeur")
    public ResponseEntity<List<ValeurStockDTO>> getValeurStockParDepot() {
        return ResponseEntity.ok(kpiService.getValeurStockParDepot());
    }

    @GetMapping("/stock/valeur/totale")
    public ResponseEntity<Map<String, Object>> getValeurStockTotale() {
        Map<String, Object> result = new HashMap<>();
        result.put("valeur", kpiService.getValeurStockTotale());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/stock/rotation")
    public ResponseEntity<List<RotationStockDTO>> getRotationStock(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getRotationStockParProduit(mois));
    }

    @GetMapping("/stock/surstock")
    public ResponseEntity<List<SurstockDTO>> getSurstocks() {
        return ResponseEntity.ok(kpiService.getTopSurstocks());
    }

    @GetMapping("/stock/obsolescence")
    public ResponseEntity<List<ObsolescenceDTO>> getObsolescence() {
        return ResponseEntity.ok(kpiService.getStocksObsolescenceRisque());
    }

    @GetMapping("/stock/precision")
    public ResponseEntity<List<PrecisionStockDTO>> getPrecisionStock() {
        return ResponseEntity.ok(kpiService.getPrecisionStockDerniereCampagne());
    }

    @GetMapping("/stock/productivite")
    public ResponseEntity<List<ProductiviteDTO>> getProductivite(
            @RequestParam(defaultValue = "30") int jours) {
        return ResponseEntity.ok(kpiService.getProductiviteParMagasinier(jours));
    }

    // ===============================
    // APIs Achats
    // ===============================

    @GetMapping("/achat/cycle-time")
    public ResponseEntity<List<CycleTimeAchatDTO>> getCycleTimeAchat(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getCycleTimeAchat(mois));
    }

    @GetMapping("/achat/otd")
    public ResponseEntity<List<OTDFournisseurDTO>> getOTDFournisseurs(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getOTDParFournisseur(mois));
    }

    @GetMapping("/achat/conformite")
    public ResponseEntity<List<TauxConformiteDTO>> getConformite(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getTauxConformiteParFournisseur(mois));
    }

    @GetMapping("/achat/litiges")
    public ResponseEntity<List<LitigeFactureDTO>> getLitiges(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getLitigesFacturesParMois(mois));
    }

    @GetMapping("/achat/concentration")
    public ResponseEntity<List<ConcentrationFournisseurDTO>> getConcentration(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getConcentrationFournisseurs(mois));
    }

    @GetMapping("/achat/evolution-prix")
    public ResponseEntity<List<EvolutionPrixDTO>> getEvolutionPrix(
            @RequestParam(defaultValue = "24") int mois) {
        return ResponseEntity.ok(kpiService.getEvolutionPrixArticles(mois));
    }

    // ===============================
    // APIs Ventes
    // ===============================

    @GetMapping("/ventes/statut-commandes")
    public ResponseEntity<List<StatutCommandeDTO>> getStatutCommandes(
            @RequestParam(defaultValue = "3") int mois) {
        return ResponseEntity.ok(kpiService.getStatutCommandesClients(mois));
    }

    @GetMapping("/ventes/annulations")
    public ResponseEntity<List<TauxAnnulationDTO>> getAnnulations(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(kpiService.getTauxAnnulationParMois(mois));
    }

    @GetMapping("/ventes/remises")
    public ResponseEntity<List<RemiseDTO>> getRemises(
            @RequestParam(defaultValue = "3") int mois) {
        return ResponseEntity.ok(kpiService.getRemisesAccordees(mois));
    }

    @GetMapping("/ventes/backlog")
    public ResponseEntity<List<BacklogDTO>> getBacklog(
            @RequestParam(defaultValue = "3") int mois) {
        return ResponseEntity.ok(kpiService.getBacklogNonServi(mois));
    }

    // ===============================
    // APIs Inventaire
    // ===============================

    @GetMapping("/inventaire/ecarts")
    public ResponseEntity<List<EcartInventaireDTO>> getEcartsInventaire(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getEcartsInventaireParCampagne(mois));
    }

    @GetMapping("/inventaire/campagnes")
    public ResponseEntity<List<CampagneAvancementDTO>> getCampagnes(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getAvancementCampagnes(mois));
    }

    @GetMapping("/inventaire/ecarts-statut")
    public ResponseEntity<List<StatutEcartDTO>> getEcartsStatut(
            @RequestParam(defaultValue = "6") int mois) {
        return ResponseEntity.ok(kpiService.getEcartsParStatut(mois));
    }

    // ===============================
    // API Dashboard Summary
    // ===============================

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getDashboardSummary() {
        return ResponseEntity.ok(kpiService.getDashboardSummary());
    }
}
