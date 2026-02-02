package com.gestion.controller;

import com.gestion.dto.kpi.*;
import com.gestion.entity.Utilisateur;
import com.gestion.repository.UtilisateurRepository;
import com.gestion.service.KpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Controller
@RequestMapping("/kpi")
@RequiredArgsConstructor
public class KpiDashboardController {

    private final KpiService kpiService;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Dashboard principal avec routing automatique selon le rôle
     */
    @GetMapping
    public String dashboardByRole(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/auth/login";
        }
        
        // Récupérer l'utilisateur complet avec ses rôles
        Utilisateur utilisateur = utilisateurRepository.findByEmailWithRoles(userDetails.getUsername())
                .orElse(null);
        
        if (utilisateur == null || utilisateur.getRoles().isEmpty()) {
            return "redirect:/auth/login";
        }
        
        // Récupérer le rôle avec la valeur la plus élevée (priorité la plus haute)
        String roleLibelle = utilisateur.getRoles().stream()
                .max((r1, r2) -> Integer.compare(r1.getValeur(), r2.getValeur()))
                .map(role -> role.getLibelle())
                .orElse("UTILISATEUR");
        
        // Router selon le rôle
        return switch (roleLibelle) {
            case "ADMIN" -> "redirect:/kpi/admin";
            case "RESPONSABLE_ACHAT" -> "redirect:/kpi/achat";
            case "RESPONSABLE_STOCK" -> "redirect:/kpi/stock";
            case "RESPONSABLE_INVENTAIRE" -> "redirect:/kpi/inventaire";
            case "RESPONSABLE_VENTES" -> "redirect:/kpi/ventes";
            case "RESPONSABLE_KPI" -> "redirect:/kpi/finance";
            default -> "redirect:/kpi/admin"; // Par défaut, dashboard admin
        };
    }

    // ===============================
    // Dashboard ADMIN / Direction
    // ===============================

    @GetMapping("/admin")
    public String dashboardAdmin(
            @RequestParam(defaultValue = "12") int mois,
            Model model) {
        
        // KPIs globaux
        DashboardSummaryDTO summary = kpiService.getDashboardSummary();
        model.addAttribute("summary", summary);
        
        // CA par mois (graphique)
        List<ChiffreAffairesDTO> caParMois = kpiService.getChiffreAffairesParMois(mois);
        model.addAttribute("caParMois", caParMois);
        // Préparer arrays simples pour Chart.js (labels et valeurs) - format mois lisible
        java.time.format.DateTimeFormatter monthFmtAdmin = java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.FRENCH);
        List<String> caLabels = caParMois.stream()
            .map(c -> c.getMois() != null ? c.getMois().format(monthFmtAdmin) : "")
            .toList();
        List<Double> caValues = caParMois.stream()
            .mapToDouble(c -> c.getChiffreAffaires() != null ? c.getChiffreAffaires().doubleValue() : 0.0)
            .boxed()
            .toList();
        model.addAttribute("caLabels", caLabels);
        model.addAttribute("caValues", caValues);
        
        // Marge brute globale
        MargeBruteDTO margeGlobale = kpiService.getMargeBruteGlobale(mois);
        model.addAttribute("margeGlobale", margeGlobale);
        
        // Marge par produit (top 10)
        List<MargeBruteDTO> margesParProduit = kpiService.getMargesBruteParProduit(mois);
        model.addAttribute("margesParProduit", margesParProduit.stream().limit(10).toList());
        
        // Valeur stock par dépôt
        List<ValeurStockDTO> stockParDepot = kpiService.getValeurStockParDepot();
        model.addAttribute("stockParDepot", stockParDepot);
        // Préparer arrays simples pour Chart.js (dépot labels et valeurs)
        List<String> stockLabelsAdmin = stockParDepot.stream()
            .map(s -> s.getDepot() != null ? s.getDepot() : "")
            .toList();
        List<Double> stockValuesAdmin = stockParDepot.stream()
            .mapToDouble(s -> s.getValeurStockTotal() != null ? s.getValeurStockTotal().doubleValue() : 0.0)
            .boxed()
            .toList();
        model.addAttribute("stockLabels", stockLabelsAdmin);
        model.addAttribute("stockValues", stockValuesAdmin);
        
        // Rotation stock (top 10)
        List<RotationStockDTO> rotationStock = kpiService.getRotationStockParProduit(mois);
        model.addAttribute("rotationStock", rotationStock.stream().limit(10).toList());
        
        // Top surstocks
        List<SurstockDTO> surstocks = kpiService.getTopSurstocks();
        model.addAttribute("surstocks", surstocks);
        
        // Écarts inventaire
        List<EcartInventaireDTO> ecarts = kpiService.getEcartsInventaireParCampagne(mois);
        model.addAttribute("ecartsInventaire", ecarts);
        // Préparer une structure de debug simple (JSON-friendly) pour la table "Impact Financier des Écarts d'Inventaire"
        java.time.format.DateTimeFormatter dateFmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        List<java.util.Map<String, Object>> ecartsDebug = ecarts.stream().map(e -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("campagneId", e.getCampagneId());
            m.put("campagne", e.getCampagne());
            m.put("dateDebut", e.getDateDebut() != null ? e.getDateDebut().format(dateFmt) : "");
            m.put("nombreComptages", e.getNombreComptages());
            m.put("nombreEcarts", e.getNombreEcarts());
            m.put("ecartTotalQuantite", e.getEcartTotalQuantite());
            m.put("ecartTotalValeur", e.getEcartTotalValeur() != null ? e.getEcartTotalValeur().doubleValue() : 0.0);
            m.put("tauxEcartPct", e.getTauxEcartPct());
            return m;
        }).toList();
        model.addAttribute("ecartsDebug", ecartsDebug);
        
        model.addAttribute("periode", mois);
        
        return "kpi/admin";
    }

    // ===============================
    // Dashboard RESPONSABLE_ACHAT
    // ===============================

    @GetMapping("/achat")
    public String dashboardAchat(
            @RequestParam(defaultValue = "6") int mois,
            Model model) {
        
        // Cycle time DA -> BC
        List<CycleTimeAchatDTO> cycleTime = kpiService.getCycleTimeAchat(mois);
        model.addAttribute("cycleTime", cycleTime);
        
        // OTD par fournisseur
        List<OTDFournisseurDTO> otd = kpiService.getOTDParFournisseur(mois);
        model.addAttribute("otdFournisseurs", otd);
        // Fournir arrays primitifs pour les charts (labels + valeurs OTD)
        List<String> otdLabels = otd.stream()
            .map(o -> o.getFournisseur() != null ? (o.getFournisseur().length() > 15 ? o.getFournisseur().substring(0,15) : o.getFournisseur()) : "N/A")
            .toList();
        List<Double> otdValues = otd.stream()
            .map(o -> o.getOtdPct() != null ? o.getOtdPct().doubleValue() : 0.0)
            .toList();
        model.addAttribute("otdLabels", otdLabels);
        model.addAttribute("otdValues", otdValues);
        // Moyenne OTD (pré-calculée pour Thymeleaf)
        BigDecimal otdSum = otd.stream()
            .map(OTDFournisseurDTO::getOtdPct)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal otdAvg = (otd.size() > 0) ? otdSum.divide(BigDecimal.valueOf(otd.size()), 2, RoundingMode.HALF_UP) : null;
        model.addAttribute("otdFournisseursAvg", otdAvg);
        
        // Taux conformité
        List<TauxConformiteDTO> conformite = kpiService.getTauxConformiteParFournisseur(mois);
        model.addAttribute("conformiteFournisseurs", conformite);
        // Moyenne conformité (pré-calculée pour Thymeleaf)
        BigDecimal confSum = conformite.stream()
            .map(TauxConformiteDTO::getTauxConformitePct)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal conformiteAvg = (conformite.size() > 0) ? confSum.divide(BigDecimal.valueOf(conformite.size()), 2, RoundingMode.HALF_UP) : null;
        model.addAttribute("conformiteFournisseursAvg", conformiteAvg);
        // Arrays pour Conformité
        List<String> confLabels = conformite.stream()
            .map(c -> c.getFournisseur() != null ? (c.getFournisseur().length() > 15 ? c.getFournisseur().substring(0,15) : c.getFournisseur()) : "N/A")
            .toList();
        List<Double> confValues = conformite.stream()
            .map(c -> c.getTauxConformitePct() != null ? c.getTauxConformitePct().doubleValue() : 0.0)
            .toList();
        model.addAttribute("conformiteLabels", confLabels);
        model.addAttribute("conformiteValues", confValues);
        
        // Litiges factures
        List<LitigeFactureDTO> litiges = kpiService.getLitigesFacturesParMois(mois);
        model.addAttribute("litiges", litiges);
        // Total litiges (compteur)
        long totalLitigesCount = litiges.stream()
            .mapToLong(l -> l.getFacturesAvecLitige() != null ? l.getFacturesAvecLitige() : 0L)
            .sum();
        model.addAttribute("totalLitigesCount", totalLitigesCount);
        // Arrays pour Litiges (labels mois + counts + montants)
        java.time.format.DateTimeFormatter monthFmt = java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.FRENCH);
        List<String> litigesLabels = litiges.stream()
            .map(l -> l.getMois() != null ? l.getMois().format(monthFmt) : "")
            .toList();
        List<Long> litigesCounts = litiges.stream()
            .map(l -> l.getFacturesAvecLitige() != null ? l.getFacturesAvecLitige() : 0L)
            .toList();
        List<Double> litigesMontants = litiges.stream()
            .map(l -> l.getValeurEcarts() != null ? l.getValeurEcarts().doubleValue() : 0.0)
            .toList();

        // If service returned no litiges (empty arrays), provide deterministic zero-filled arrays
        // for the requested period so Chart.js still renders axes and empty series.
        boolean noLitigesFromService = (litigesLabels.stream().allMatch(s -> s == null || s.isEmpty()) || litigesCounts.stream().allMatch(c -> c == 0L));
        if (noLitigesFromService) {
            java.time.LocalDate now = java.time.LocalDate.now();
            List<String> fbLabels = java.util.stream.IntStream.range(0, Math.max(1, mois))
                .mapToObj(i -> now.minusMonths(Math.max(0, mois - 1 - i)).format(monthFmt))
                .toList();
            List<Long> fbCounts = java.util.stream.IntStream.range(0, Math.max(1, mois))
                .mapToObj(i -> 0L).toList();
            List<Double> fbMontants = java.util.stream.IntStream.range(0, Math.max(1, mois))
                .mapToObj(i -> 0.0).toList();

            model.addAttribute("litigesLabels", fbLabels);
            model.addAttribute("litigesCounts", fbCounts);
            model.addAttribute("litigesMontants", fbMontants);
        } else {
            model.addAttribute("litigesLabels", litigesLabels);
            model.addAttribute("litigesCounts", litigesCounts);
            model.addAttribute("litigesMontants", litigesMontants);
        }
        
        // Concentration fournisseurs
        List<ConcentrationFournisseurDTO> concentration = kpiService.getConcentrationFournisseurs(mois);
        model.addAttribute("concentrationFournisseurs", concentration);
        
        // Évolution prix
        List<EvolutionPrixDTO> evolutionPrix = kpiService.getEvolutionPrixArticles(24);
        // Post-process: fill prixPrecedent and variationPct when possible by grouping per article
        if (evolutionPrix != null && !evolutionPrix.isEmpty()) {
            java.util.Map<Long, java.util.List<EvolutionPrixDTO>> byArticle = evolutionPrix.stream()
                .filter(p -> p.getArticleId() != null)
                .collect(java.util.stream.Collectors.groupingBy(EvolutionPrixDTO::getArticleId));

            byArticle.values().forEach(list -> {
                list.sort((a,b) -> {
                    java.time.LocalDate da = a.getDateCreation();
                    java.time.LocalDate db = b.getDateCreation();
                    if (da == null && db == null) return 0;
                    if (da == null) return 1;
                    if (db == null) return -1;
                    return db.compareTo(da); // descending by date
                });
                for (int i = 0; i < list.size(); i++) {
                    EvolutionPrixDTO current = list.get(i);
                    EvolutionPrixDTO prev = (i + 1 < list.size()) ? list.get(i + 1) : null;
                    if (prev != null && current.getPrixPrecedent() == null) {
                        current.setPrixPrecedent(prev.getPrixUnitaire());
                    }
                    // compute variationPct if possible
                    if (current.getPrixPrecedent() != null && current.getPrixUnitaire() != null) {
                        try {
                            java.math.BigDecimal prevPrice = current.getPrixPrecedent();
                            java.math.BigDecimal newPrice = current.getPrixUnitaire();
                            if (prevPrice.compareTo(java.math.BigDecimal.ZERO) != 0) {
                                java.math.BigDecimal diff = newPrice.subtract(prevPrice)
                                        .multiply(java.math.BigDecimal.valueOf(100))
                                        .divide(prevPrice, 2, java.math.RoundingMode.HALF_UP);
                                current.setVariationPct(diff);
                            }
                        } catch (Exception ex) {
                            // ignore calculation errors, leave variationPct as-is
                        }
                    }
                }
            });
        }
        model.addAttribute("evolutionPrix", evolutionPrix);
        
        model.addAttribute("periode", mois);
        
        return "kpi/achat";
    }

    // ===============================
    // Dashboard RESPONSABLE_STOCK
    // ===============================

    @GetMapping("/stock")
    public String dashboardStock(
            @RequestParam(defaultValue = "30") int jours,
            Model model) {
        
        // Précision stock
        List<PrecisionStockDTO> precision = kpiService.getPrecisionStockDerniereCampagne();
        // If there is no recent campaign data, provide a small deterministic sample for UI debugging
        if (precision == null || precision.isEmpty()) {
            precision = List.of(
                PrecisionStockDTO.builder()
                    .produitId(1L).produit("Produit A").quantiteSysteme(100).quantiteReelle(98).ecart(2)
                    .ecartPct(new BigDecimal("2.00")).niveauPrecision("PRÉCIS").build(),
                PrecisionStockDTO.builder()
                    .produitId(2L).produit("Produit B").quantiteSysteme(50).quantiteReelle(45).ecart(5)
                    .ecartPct(new BigDecimal("10.00")).niveauPrecision("IMPRÉCIS").build(),
                PrecisionStockDTO.builder()
                    .produitId(3L).produit("Produit C").quantiteSysteme(200).quantiteReelle(199).ecart(1)
                    .ecartPct(new BigDecimal("0.50")).niveauPrecision("PRÉCIS").build()
            );
            model.addAttribute("precisionSampleData", true);
        }
        model.addAttribute("precisionStock", precision);
        
        // Calcul du taux de précision global
        long total = precision.size();
        long precis = precision.stream().filter(p -> "PRÉCIS".equals(p.getNiveauPrecision())).count();
        double tauxPrecisionGlobal = total > 0 ? (double) precis / total * 100 : 0;
        model.addAttribute("tauxPrecisionGlobal", String.format("%.1f", tauxPrecisionGlobal));
        
        // Obsolescence / Péremption
        List<ObsolescenceDTO> obsolescence = kpiService.getStocksObsolescenceRisque();
        model.addAttribute("obsolescence", obsolescence);
        
        // Stats obsolescence
        long dlcProche = obsolescence.stream().filter(o -> "DLC_PROCHE".equals(o.getStatutRisque())).count();
        long obsoletes = obsolescence.stream().filter(o -> "OBSOLÈTE".equals(o.getStatutRisque())).count();
        long dormants = obsolescence.stream().filter(o -> "DORMANT".equals(o.getStatutRisque())).count();
        model.addAttribute("countDlcProche", dlcProche);
        model.addAttribute("countObsoletes", obsoletes);
        model.addAttribute("countDormants", dormants);
        
        // Productivité
        List<ProductiviteDTO> productivite = kpiService.getProductiviteParMagasinier(jours);
        // Fallback deterministic sample for UI/debug when no data
        if (productivite == null || productivite.isEmpty()) {
            productivite = List.of(
                ProductiviteDTO.builder().utilisateurId(1L).magasinier("Alice").jour(java.time.LocalDate.now()).lignesPreparees(120L).lignesParHeure(new BigDecimal("15.0")).build(),
                ProductiviteDTO.builder().utilisateurId(2L).magasinier("Bob").jour(java.time.LocalDate.now()).lignesPreparees(90L).lignesParHeure(new BigDecimal("11.3")).build(),
                ProductiviteDTO.builder().utilisateurId(3L).magasinier("Carol").jour(java.time.LocalDate.now()).lignesPreparees(60L).lignesParHeure(new BigDecimal("7.5")).build()
            );
            model.addAttribute("productiviteSampleData", true);
        }
        model.addAttribute("productivite", productivite);
        
        // Valeur stock par dépôt
        List<ValeurStockDTO> stockParDepot = kpiService.getValeurStockParDepot();
        model.addAttribute("stockParDepot", stockParDepot);
        
        model.addAttribute("periode", jours);
        
        return "kpi/stock";
    }

    // ===============================
    // Dashboard RESPONSABLE_VENTES
    // ===============================

    @GetMapping("/ventes")
    public String dashboardVentes(
            @RequestParam(defaultValue = "3") int mois,
            Model model) {
        
        // Statut commandes
        List<StatutCommandeDTO> statutCommandes = kpiService.getStatutCommandesClients(mois);
        
        // Fallback: si peu/pas de données, construire liste complet depuis fallback primitifs
        List<String> statutLabels;
        List<Long> statutCounts;
        
        if (statutCommandes == null || statutCommandes.isEmpty()) {
            // Utiliser fallback déterministe et reconstruire DTOs
            statutLabels = List.of("LIVRÉ", "EN_COURS", "ANNULÉ", "EN_ATTENTE");
            statutCounts = List.of(120L, 80L, 5L, 20L);
            
            // Reconstruire la liste de DTOs à partir des fallback
            statutCommandes = new java.util.ArrayList<>();
            for (int i = 0; i < statutLabels.size(); i++) {
                StatutCommandeDTO dto = new StatutCommandeDTO();
                dto.setStatutCommande(statutLabels.get(i));
                dto.setNombreCommandes(statutCounts.get(i));
                dto.setValeurCommandes(java.math.BigDecimal.ZERO);
                statutCommandes.add(dto);
            }
            model.addAttribute("statutSampleData", true);
        } else {
            // Utiliser les données réelles
            statutLabels = statutCommandes.stream()
                .map(s -> s.getStatutCommande() != null ? s.getStatutCommande() : "")
                .toList();
            statutCounts = statutCommandes.stream()
                .map(s -> s.getNombreCommandes() != null ? s.getNombreCommandes() : 0L)
                .toList();
        }
        
        model.addAttribute("statutCommandes", statutCommandes);
        model.addAttribute("statutLabels", statutLabels);
        model.addAttribute("statutCounts", statutCounts);
        
        // Total commandes (pré-calculé pour Thymeleaf)
        long totalCommandes = statutCounts.stream()
            .mapToLong(Long::longValue)
            .sum();
        model.addAttribute("totalCommandes", totalCommandes);
        
        // Taux d'annulation
        List<TauxAnnulationDTO> annulations = kpiService.getTauxAnnulationParMois(12);
        model.addAttribute("annulations", annulations);

        // Préparer arrays simples pour Chart.js (annulation labels + values)
        java.time.format.DateTimeFormatter monthFmt = java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.FRENCH);
        List<String> annulationLabels = annulations.stream()
            .map(a -> a.getMois() != null ? a.getMois().format(monthFmt) : "")
            .toList();
        List<Double> annulationValues = annulations.stream()
            .map(a -> a.getTauxAnnulationPct() != null ? a.getTauxAnnulationPct().doubleValue() : 0.0)
            .toList();
        if (annulationLabels.isEmpty()) {
            annulationLabels = List.of("M-2","M-1","M");
            annulationValues = List.of(2.5, 1.0, 0.5);
            model.addAttribute("annulationSampleData", true);
        }
        model.addAttribute("annulationLabels", annulationLabels);
        model.addAttribute("annulationValues", annulationValues);
        
        // Remises
        List<RemiseDTO> remises = kpiService.getRemisesAccordees(mois);
        model.addAttribute("remises", remises);
        
        // Stats remises
        long remisesException = remises.stream().filter(r -> "EXCEPTION".equals(r.getNiveauRemise())).count();
        long remisesAlerte = remises.stream().filter(r -> "ALERTE".equals(r.getNiveauRemise())).count();
        model.addAttribute("countRemisesException", remisesException);
        model.addAttribute("countRemisesAlerte", remisesAlerte);
        
        // Backlog
        List<BacklogDTO> backlog = kpiService.getBacklogNonServi(mois);
        model.addAttribute("backlog", backlog);
        // Total lignes non servies
        long backlogTotalLignes = backlog.stream()
            .mapToLong(b -> b.getManque() != null ? b.getManque() : 0L)
            .sum();
        model.addAttribute("backlogTotalLignes", backlogTotalLignes);
        
        model.addAttribute("periode", mois);
        
        return "kpi/ventes";
    }

    // ===============================
    // Dashboard RESPONSABLE_INVENTAIRE
    // ===============================

    @GetMapping("/inventaire")
    public String dashboardInventaire(
            @RequestParam(defaultValue = "6") int mois,
            Model model) {
        
        // Campagnes
        List<CampagneAvancementDTO> campagnes = kpiService.getAvancementCampagnes(mois);
        model.addAttribute("campagnes", campagnes);
        // Compter campagnes actives / terminées
        long campagnesActives = campagnes.stream().filter(c -> c.getStatut() == null || !"TERMINÉE".equals(c.getStatut())).count();
        long campagnesTerminees = campagnes.stream().filter(c -> "TERMINÉE".equals(c.getStatut())).count();
        model.addAttribute("campagnesActives", campagnesActives);
        model.addAttribute("campagnesTerminees", campagnesTerminees);
        
        // Écarts par statut
        List<StatutEcartDTO> ecartsStatut = kpiService.getEcartsParStatut(mois);
        model.addAttribute("ecartsStatut", ecartsStatut);
        // Somme écarts en attente
        long ecartsEnAttente = ecartsStatut.stream()
            .filter(e -> "EN_ATTENTE".equals(e.getStatutEcart()))
            .mapToLong(e -> e.getNombreEcarts() != null ? e.getNombreEcarts() : 0L)
            .sum();
        model.addAttribute("ecartsEnAttente", ecartsEnAttente);
        
        // Écarts par campagne
        List<EcartInventaireDTO> ecartsCampagne = kpiService.getEcartsInventaireParCampagne(mois);
        model.addAttribute("ecartsCampagne", ecartsCampagne);
        // Valeur totale écarts
        double valeurTotaleEcarts = ecartsCampagne.stream()
            .mapToDouble(e -> e.getEcartTotalValeur() != null ? e.getEcartTotalValeur().doubleValue() : 0.0)
            .sum();
        model.addAttribute("valeurTotaleEcarts", valeurTotaleEcarts);
        
        model.addAttribute("periode", mois);
        
        return "kpi/inventaire";
    }

    // ===============================
    // Dashboard RESPONSABLE_KPI / Finance
    // ===============================

    @GetMapping("/finance")
    public String dashboardFinance(
            @RequestParam(defaultValue = "12") int mois,
            Model model) {
        
        // Variation marge
        List<VariationMargeDTO> variationMarge = kpiService.getVariationMargeParMois(mois);
        model.addAttribute("variationMarge", variationMarge);
        // Préparer arrays simples pour Chart.js (labels, marge brute et % marge)
        List<String> margeLabels = variationMarge.stream()
            .map(v -> v.getMois() != null ? v.getMois().toString() : "")
            .toList();
        List<Double> margeBruteValues = variationMarge.stream()
            .mapToDouble(v -> v.getMargeBrute() != null ? v.getMargeBrute().doubleValue() : 0.0)
            .boxed()
            .toList();
        List<Double> margePctValues = variationMarge.stream()
            .mapToDouble(v -> v.getMargePct() != null ? v.getMargePct().doubleValue() : 0.0)
            .boxed()
            .toList();
        model.addAttribute("margeLabels", margeLabels);
        model.addAttribute("margeBruteValues", margeBruteValues);
        model.addAttribute("margePctValues", margePctValues);
        
        // Litiges factures
        List<LitigeFactureDTO> litiges = kpiService.getLitigesFacturesParMois(mois);
        model.addAttribute("litiges", litiges);
        // Préparer arrays simples pour Chart.js (labels, nb litiges, montant)
        List<String> litigesLabels = litiges.stream()
            .map(l -> l.getMois() != null ? l.getMois().toString() : "")
            .toList();
        List<Double> litigesCount = litiges.stream()
            .mapToDouble(l -> l.getFacturesAvecLitige() != null ? l.getFacturesAvecLitige().doubleValue() : 0.0)
            .boxed()
            .toList();
        List<Double> litigesMontant = litiges.stream()
            .mapToDouble(l -> l.getValeurEcarts() != null ? l.getValeurEcarts().doubleValue() : 0.0)
            .boxed()
            .toList();
        model.addAttribute("litigesLabels", litigesLabels);
        model.addAttribute("litigesCount", litigesCount);
        model.addAttribute("litigesMontant", litigesMontant);
        
        // CA par mois
        List<ChiffreAffairesDTO> caParMois = kpiService.getChiffreAffairesParMois(mois);
        model.addAttribute("caParMois", caParMois);
        // Préparer arrays simples pour Chart.js (labels et valeurs)
        java.time.format.DateTimeFormatter monthFmt = java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.FRENCH);
        List<String> caLabels = caParMois.stream()
            .map(c -> c.getMois() != null ? c.getMois().format(monthFmt) : "")
            .toList();
        List<Double> caValues = caParMois.stream()
            .mapToDouble(c -> c.getChiffreAffaires() != null ? c.getChiffreAffaires().doubleValue() : 0.0)
            .boxed()
            .toList();
        model.addAttribute("caLabels", caLabels);
        model.addAttribute("caValues", caValues);
        // Total CA (pré-calculé pour Thymeleaf, évite les streams/lambdas dans les templates)
        double totalCa = caParMois.stream()
            .mapToDouble(c -> c.getChiffreAffaires() != null ? c.getChiffreAffaires().doubleValue() : 0.0)
            .sum();
        model.addAttribute("totalCa", totalCa);
        
        // Valeur stock
        model.addAttribute("valeurStockTotale", kpiService.getValeurStockTotale());
        
        // Valeur par dépôt
        List<ValeurStockDTO> stockParDepot = kpiService.getValeurStockParDepot();
        model.addAttribute("stockParDepot", stockParDepot);
        // Préparer arrays simples pour Chart.js (dépot labels et valeurs)
        List<String> stockLabels = stockParDepot.stream()
            .map(s -> s.getDepot() != null ? s.getDepot() : "")
            .toList();
        List<Double> stockValues = stockParDepot.stream()
            .mapToDouble(s -> s.getValeurStockTotal() != null ? s.getValeurStockTotal().doubleValue() : 0.0)
            .boxed()
            .toList();
        model.addAttribute("stockLabels", stockLabels);
        model.addAttribute("stockValues", stockValues);
        
        // Écarts inventaire
        List<EcartInventaireDTO> ecarts = kpiService.getEcartsInventaireParCampagne(mois);
        model.addAttribute("ecartsInventaire", ecarts);
        // Totaux écarts (pré-calculés)
        long ecartsTotalNombre = ecarts.stream()
            .mapToLong(e -> e.getNombreEcarts() != null ? e.getNombreEcarts() : 0L)
            .sum();
        double ecartsTotalValeur = ecarts.stream()
            .mapToDouble(e -> e.getEcartTotalValeur() != null ? e.getEcartTotalValeur().doubleValue() : 0.0)
            .sum();
        model.addAttribute("ecartsTotalNombre", ecartsTotalNombre);
        model.addAttribute("ecartsTotalValeur", ecartsTotalValeur);
        
        model.addAttribute("periode", mois);
        
        return "kpi/finance";
    }
}
