package com.gestion.controller;

import com.gestion.dto.ValorisationGlobaleDto;
import com.gestion.entity.Depot;
import com.gestion.entity.Emplacement;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/valorisation-stock")
@RequiredArgsConstructor
public class ValorisationStockController {

    private final StockValuationService stockValuationService;
    private final ProduitService produitService;
    private final SiteService siteService;
    private final DepotService depotService;
    private final EmplacementService emplacementService;

    /**
     * Affiche la page de valorisation du stock
     * @param typeValorisation Type de valorisation: "COUT_REEL" ou "CMUP" (défaut: COUT_REEL)
     * @param produitId Filtre optionnel par produit
     * @param siteId Filtre optionnel par site
     * @param depotId Filtre optionnel par dépôt  
     * @param emplacementId Filtre optionnel par emplacement
     * @param methodeSortie Filtre optionnel par méthode de sortie (FIFO, LIFO, FEFO)
     */
    @GetMapping
    public String valorisationStock(Model model,
                                    @RequestParam(required = false, defaultValue = "COUT_REEL") String typeValorisation,
                                    @RequestParam(required = false) Long produitId,
                                    @RequestParam(required = false) Long siteId,
                                    @RequestParam(required = false) Long depotId,
                                    @RequestParam(required = false) Long emplacementId,
                                    @RequestParam(required = false) String methodeSortie) {
        
        // Récupérer la valorisation globale avec les détails
        ValorisationGlobaleDto valorisation = stockValuationService.getValorisationGlobale(
                typeValorisation, produitId, siteId, depotId, emplacementId, methodeSortie);
        
        model.addAttribute("valorisation", valorisation);
        model.addAttribute("typeValorisation", typeValorisation);
        model.addAttribute("selectedProduitId", produitId);
        model.addAttribute("selectedSiteId", siteId);
        model.addAttribute("selectedDepotId", depotId);
        model.addAttribute("selectedEmplacementId", emplacementId);
        model.addAttribute("selectedMethodeSortie", methodeSortie);
        
        // Données pour les filtres
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("sites", siteService.findAll());
        
        // Dépôts filtrés par site si siteId est sélectionné
        if (siteId != null) {
            model.addAttribute("depots", depotService.findBySiteActifs(siteId));
        } else {
            model.addAttribute("depots", depotService.findActifs());
        }
        
        // Emplacements filtrés par dépôt si depotId est sélectionné
        if (depotId != null) {
            model.addAttribute("emplacements", emplacementService.findByDepotActifs(depotId));
        } else if (siteId != null) {
            // Si seulement le site est sélectionné, montrer les emplacements de tous les dépôts du site
            model.addAttribute("emplacements", emplacementService.findBySite(siteId));
        } else {
            model.addAttribute("emplacements", emplacementService.findActifs());
        }
        
        return "stocks/valorisation_stock";
    }

    /**
     * API pour récupérer les dépôts d'un site (pour le filtrage dynamique AJAX)
     */
    @GetMapping("/api/depots-by-site")
    @ResponseBody
    public ResponseEntity<List<DepotSimpleDto>> getDepotsBySite(@RequestParam(required = false) Long siteId) {
        List<Depot> depots;
        if (siteId != null) {
            depots = depotService.findBySiteActifs(siteId);
        } else {
            depots = depotService.findActifs();
        }
        List<DepotSimpleDto> dtos = depots.stream()
                .map(d -> new DepotSimpleDto(d.getId(), d.getNom()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * API pour récupérer les emplacements d'un dépôt (pour le filtrage dynamique AJAX)
     */
    @GetMapping("/api/emplacements-by-depot")
    @ResponseBody
    public ResponseEntity<List<EmplacementSimpleDto>> getEmplacementsByDepot(@RequestParam(required = false) Long depotId) {
        List<Emplacement> emplacements;
        if (depotId != null) {
            emplacements = emplacementService.findByDepotActifs(depotId);
        } else {
            emplacements = emplacementService.findActifs();
        }
        List<EmplacementSimpleDto> dtos = emplacements.stream()
                .map(e -> new EmplacementSimpleDto(e.getId(), e.getCode(), e.getLibelle()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // DTOs simples pour les réponses API
    public record DepotSimpleDto(Long id, String nom) {}
    public record EmplacementSimpleDto(Long id, String code, String libelle) {}
}
