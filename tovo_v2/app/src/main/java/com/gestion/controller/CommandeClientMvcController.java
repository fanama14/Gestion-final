package com.gestion.controller;

import com.gestion.entity.BonCommandeClient;
import com.gestion.entity.FactureProforma;
import com.gestion.entity.Utilisateur;
import com.gestion.service.BonCommandeClientService;
import com.gestion.service.DevisService;
import com.gestion.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/commandes-client")
@RequiredArgsConstructor
public class CommandeClientMvcController {

    private final BonCommandeClientService commandeService;
    private final DevisService devisService;
    private final UtilisateurService utilisateurService;

    @GetMapping
    public String listCommandes(Model model,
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
                .collect(Collectors.toList());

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

        return "commandes-client/list";
    }

    @GetMapping("/{id}")
    public String viewCommande(@PathVariable Long id, Model model) {
        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            model.addAttribute("commande", commande.get());
            
            // Ajouter les réservations liées à la commande
            model.addAttribute("reservations", commandeService.getReservationsCommande(id));
            model.addAttribute("hasReservations", commandeService.hasReservationsActives(id));
            
            return "commandes-client/view";
        }
        return "redirect:/commandes-client";
    }

    @PostMapping("/from-devis/{devisId}")
    public String createFromDevis(@PathVariable Long devisId, RedirectAttributes redirectAttributes) {
        try {
            Optional<FactureProforma> devis = devisService.findById(devisId);
            if (devis.isPresent()) {
                BonCommandeClient commande = commandeService.createFromDevis(devis.get());
                redirectAttributes.addFlashAttribute("success", "Commande créée avec succès depuis le devis");
                return "redirect:/commandes-client/" + commande.getId();
            } else {
                redirectAttributes.addFlashAttribute("error", "Devis non trouvé");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création de la commande: " + e.getMessage());
        }
        return "redirect:/devis";
    }

    @PostMapping("/{id}/confirmer")
    public String confirmerCommande(@PathVariable Long id, 
                                     @RequestParam(required = false, defaultValue = "false") boolean creerReservation,
                                     Authentication authentication, 
                                     RedirectAttributes redirectAttributes) {
        try {
            // Récupérer l'utilisateur connecté
            Utilisateur utilisateur = getUtilisateurFromAuth(authentication);
            
            if (creerReservation) {
                // Confirmer la commande avec réservations
                BonCommandeClient commande = commandeService.confirmerCommandeAvecReservation(id, utilisateur);
                redirectAttributes.addFlashAttribute("success", "Commande confirmée avec succès et stock réservé");
            } else {
                // Confirmer la commande sans réservations
                BonCommandeClient commande = commandeService.confirmerCommande(id);
                redirectAttributes.addFlashAttribute("success", "Commande confirmée avec succès (sans réservation de stock)");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la confirmation: " + e.getMessage());
        }
        return "redirect:/commandes-client/" + id;
    }

    /**
     * Récupère l'utilisateur depuis l'authentification ou retourne un utilisateur par défaut
     */
    private Utilisateur getUtilisateurFromAuth(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return utilisateurService.findByEmail(authentication.getName())
                    .orElseGet(() -> utilisateurService.findById(1L)
                            .orElse(createDefaultUser()));
        }
        return utilisateurService.findById(1L)
                .orElse(createDefaultUser());
    }

    /**
     * Crée un utilisateur par défaut si aucun n'existe
     */
    private Utilisateur createDefaultUser() {
        Utilisateur user = new Utilisateur();
        user.setId(1L);
        user.setNom("Système");
        user.setEmail("system@gestion.com");
        return user;
    }

    @PostMapping("/{id}/creer-reservations")
    public String creerReservations(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            Optional<BonCommandeClient> commandeOpt = commandeService.findById(id);
            if (commandeOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Commande non trouvée");
                return "redirect:/commandes-client";
            }
            
            BonCommandeClient commande = commandeOpt.get();
            
            // Vérifier que la commande est confirmée
            if (commande.getStatut() != 1) {
                redirectAttributes.addFlashAttribute("error", "La commande doit être confirmée pour créer des réservations");
                return "redirect:/commandes-client/" + id;
            }
            
            // Vérifier qu'il n'y a pas déjà des réservations
            if (commandeService.hasReservationsActives(id)) {
                redirectAttributes.addFlashAttribute("warning", "Cette commande a déjà des réservations actives");
                return "redirect:/commandes-client/" + id;
            }
            
            // Récupérer l'utilisateur connecté
            Utilisateur utilisateur = getUtilisateurFromAuth(authentication);
            
            // Créer les réservations
            commandeService.creerReservationsStock(commande, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Réservations de stock créées avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création des réservations: " + e.getMessage());
        }
        return "redirect:/commandes-client/" + id;
    }

    @PostMapping("/{id}/livrer")
    public String livrerCommande(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonCommandeClient commande = commandeService.livrerCommande(id);
            redirectAttributes.addFlashAttribute("success", "Commande marquée comme livrée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la livraison: " + e.getMessage());
        }
        return "redirect:/commandes-client/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteCommande(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            commandeService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Commande supprimée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression: " + e.getMessage());
        }
        return "redirect:/commandes-client";
    }
}