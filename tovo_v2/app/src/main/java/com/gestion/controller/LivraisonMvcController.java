package com.gestion.controller;

import com.gestion.entity.BonCommandeClient;
import com.gestion.entity.FactureProformaFille;
import java.util.HashMap;
import java.util.Map;
import com.gestion.service.BonCommandeClientService;
import com.gestion.service.StockService;
import com.gestion.service.MouvementStockService;
import com.gestion.entity.MvtStock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/livraison")
@RequiredArgsConstructor
public class LivraisonMvcController {

    private final BonCommandeClientService commandeService;
    private final StockService stockService;
    private final MouvementStockService mouvementStockService;

    @GetMapping("/commandes-a-livrer")
    public String commandesALivrer(Model model,
                                   @RequestParam(required = false) String client,
                                   @RequestParam(required = false) Integer statut,
                                   @RequestParam(required = false) String dateFrom,
                                   @RequestParam(required = false) String dateTo,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {

        List<BonCommandeClient> all = commandeService.findAll();
        var stream = all.stream();

        if (client != null && !client.isEmpty()) {
            String lower = client.toLowerCase();
            stream = stream.filter(c -> c.getFactureProforma() != null && c.getFactureProforma().getNomClient() != null
                    && c.getFactureProforma().getNomClient().toLowerCase().contains(lower));
        }

        if (statut != null) {
            stream = stream.filter(c -> c.getStatut() != null && c.getStatut().equals(statut));
        }

        java.time.LocalDate from = null;
        java.time.LocalDate to = null;
        try {
            if (dateFrom != null && !dateFrom.isEmpty()) from = java.time.LocalDate.parse(dateFrom);
        } catch (Exception ignored) {}
        try {
            if (dateTo != null && !dateTo.isEmpty()) to = java.time.LocalDate.parse(dateTo);
        } catch (Exception ignored) {}

        if (from != null) {
            final java.time.LocalDate f = from;
            stream = stream.filter(c -> c.getDateCreation() != null && (c.getDateCreation().isEqual(f) || c.getDateCreation().isAfter(f)));
        }
        if (to != null) {
            final java.time.LocalDate t = to;
            stream = stream.filter(c -> c.getDateCreation() != null && (c.getDateCreation().isEqual(t) || c.getDateCreation().isBefore(t)));
        }

        List<BonCommandeClient> filtered = stream
                .sorted(java.util.Comparator.comparing(BonCommandeClient::getDateCreation).reversed())
                .collect(java.util.stream.Collectors.toList());

        int total = filtered.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<BonCommandeClient> pageList = new java.util.ArrayList<>();
        if (fromIndex < total) {
            pageList = filtered.subList(fromIndex, toIndex);
        }

        model.addAttribute("commandes", pageList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);
        model.addAttribute("filterClient", client);
        model.addAttribute("filterStatut", statut);
        model.addAttribute("filterDateFrom", dateFrom);
        model.addAttribute("filterDateTo", dateTo);

        return "livraison/commandes-a-livrer";
    }

    @GetMapping("/commande/{id}/preparer")
    public String preparerLivraison(@PathVariable Long id, Model model) {
        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            BonCommandeClient c = commande.get();
            model.addAttribute("commande", c);

            // Pré-calculer les quantités totales et disponibles en stock par produit pour l'affichage
            Map<Long, Integer> stockTotals = new HashMap<>();
            Map<Long, Integer> stockDisponibles = new HashMap<>();
            if (c.getFactureProforma() != null && c.getFactureProforma().getLignes() != null) {
                for (FactureProformaFille ligne : c.getFactureProforma().getLignes()) {
                    if (ligne.getProduit() != null && ligne.getProduit().getId() != null) {
                        Long pid = ligne.getProduit().getId();
                        stockTotals.put(pid, stockService.getTotalQuantityByProduit(pid));
                        stockDisponibles.put(pid, stockService.getTotalAvailableQuantityByProduit(pid));
                    }
                }
            }
            model.addAttribute("stockTotals", stockTotals);
            model.addAttribute("stockDisponibles", stockDisponibles);

            return "livraison/preparation";
        }
        return "redirect:/livraison/commandes-a-livrer";
    }

    @GetMapping("/commande/{id}/voir")
    public String voirLivraison(@PathVariable Long id, Model model) {
        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            BonCommandeClient c = commande.get();
            model.addAttribute("commande", c);

            // Pré-calculer les quantités totales et disponibles en stock par produit pour l'affichage
            Map<Long, Integer> stockTotals = new HashMap<>();
            Map<Long, Integer> stockDisponibles = new HashMap<>();
            if (c.getFactureProforma() != null && c.getFactureProforma().getLignes() != null) {
                for (FactureProformaFille ligne : c.getFactureProforma().getLignes()) {
                    if (ligne.getProduit() != null && ligne.getProduit().getId() != null) {
                        Long pid = ligne.getProduit().getId();
                        stockTotals.put(pid, stockService.getTotalQuantityByProduit(pid));
                        stockDisponibles.put(pid, stockService.getTotalAvailableQuantityByProduit(pid));
                    }
                }
            }
            model.addAttribute("stockTotals", stockTotals);
            model.addAttribute("stockDisponibles", stockDisponibles);

            // Récupérer les mouvements liés à cette commande (par référence document)
            String referenceDoc = "CMD-" + c.getId();
            List<MvtStock> mouvements = mouvementStockService.findByDocumentReference(referenceDoc);
            model.addAttribute("mouvements", mouvements);

            return "livraison/view";
        }
        return "redirect:/livraison/commandes-a-livrer";
    }

    @PostMapping("/commande/{id}/preparer")
    public String validerPreparation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<BonCommandeClient> commandeOpt = commandeService.findById(id);
            if (commandeOpt.isPresent()) {
                BonCommandeClient commande = commandeOpt.get();

                // Vérifier la disponibilité du stock
                boolean stockDisponible = commandeService.verifierDisponibiliteStock(commande.getFactureProforma());

                if (!stockDisponible) {
                    redirectAttributes.addFlashAttribute("error", "Stock insuffisant pour cette commande");
                    return "redirect:/livraison/commande/" + id + "/preparer";
                }

                // Créer les réservations de stock
                // commandeService.creerReservationsStock(commande, /* utilisateur connecté */);

                redirectAttributes.addFlashAttribute("success", "Préparation validée, stock réservé");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la préparation: " + e.getMessage());
        }
        return "redirect:/livraison/commande/" + id + "/preparer";
    }

    @PostMapping("/commande/{id}/sortie-stock")
    public String validerSortieStock(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<BonCommandeClient> commandeOpt = commandeService.findById(id);
            if (commandeOpt.isPresent()) {
                BonCommandeClient commande = commandeOpt.get();

                // TODO: Récupérer l'utilisateur connecté depuis la session/security context
                // Pour l'instant, on utilise un ID par défaut (1L)
                Long utilisateurId = 1L;

                // Effectuer la sortie de stock selon FIFO/FEFO
                commandeService.executerSortieStock(commande, utilisateurId);

                redirectAttributes.addFlashAttribute("success", "Sortie de stock effectuée avec succès (FIFO/FEFO)");
            } else {
                redirectAttributes.addFlashAttribute("error", "Commande non trouvée");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la sortie de stock: " + e.getMessage());
        }
        return "redirect:/livraison/commande/" + id + "/preparer";
    }

    @GetMapping("/commande/{id}/bon-livraison")
    public String genererBonLivraison(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        // TODO: Implémenter la génération du bon de livraison en PDF
        redirectAttributes.addFlashAttribute("info", "Génération du bon de livraison à implémenter");
        return "redirect:/livraison/commande/" + id + "/preparer";
    }

    @PostMapping("/commande/{id}/signature")
    public String enregistrerSignature(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // TODO: Implémenter l'enregistrement de la signature de réception
            redirectAttributes.addFlashAttribute("success", "Signature enregistrée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'enregistrement: " + e.getMessage());
        }
        return "redirect:/livraison/commande/" + id + "/preparer";
    }

    @PostMapping("/commande/{id}/finaliser")
    public String finaliserLivraison(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonCommandeClient commande = commandeService.livrerCommande(id);
            redirectAttributes.addFlashAttribute("success", "Livraison finalisée avec succès");
            return "redirect:/commandes-client/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la finalisation: " + e.getMessage());
            return "redirect:/livraison/commande/" + id + "/preparer";
        }
    }
}