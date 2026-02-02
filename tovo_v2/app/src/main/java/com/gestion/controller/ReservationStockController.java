package com.gestion.controller;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.service.*;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationStockController {

    private final ReservationStockService reservationStockService;
    private final StockService stockService;
    private final UtilisateurService utilisateurService;
    private final FactureProformaService factureProformaService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String statut) {
        
        List<ReservationStock> reservations;
        String titre = "Reservations de stock";
        
        if ("ACTIVE".equals(statut)) {
            reservations = reservationStockService.findActives();
            titre = "Reservations actives";
        } else {
            reservations = reservationStockService.findAll();
        }

        model.addAttribute("reservations", reservationStockService.toDtoList(reservations));
        model.addAttribute("titre", titre);
        model.addAttribute("countActives", reservationStockService.countActives());
        model.addAttribute("countTotal", reservationStockService.count());

        return "reservations/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long stockId, Model model) {
        model.addAttribute("stocks", stockService.toDtoList(stockService.findStockDisponible()));
        model.addAttribute("selectedStockId", stockId);
        model.addAttribute("facturesProforma", factureProformaService.findAll());
        return "reservations/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long stockId,
                       @RequestParam Integer quantite,
                       @RequestParam(required = false) Long factureProformaId,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = getUtilisateur(authentication);
            
            // Créer la réservation via le service (qui crée l'entité ReservationStock)
            reservationStockService.creerReservation(stockId, quantite, factureProformaId, null, utilisateur);
            
            redirectAttributes.addFlashAttribute("success", 
                    "Réservation créée avec succès. " + quantite + " unités réservées.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/reservations";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        ReservationStock reservation = reservationStockService.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation non trouvee"));
        model.addAttribute("reservation", reservationStockService.toDto(reservation));
        return "reservations/view";
    }

    @PostMapping("/liberer/{id}")
    public String liberer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reservationStockService.libererReservation(id);
            redirectAttributes.addFlashAttribute("success", "Réservation libérée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/confirmer/{id}")
    public String confirmer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reservationStockService.confirmerReservation(id);
            redirectAttributes.addFlashAttribute("success", "Réservation confirmée - sortie de stock effectuée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/reservations";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reservationStockService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Reservation supprimee avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/reservations";
    }

    private Utilisateur getUtilisateur(Authentication authentication) {
        if (authentication != null) {
            return utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        }
        return utilisateurService.findById(1L)
                .orElseThrow(() -> new RuntimeException("Utilisateur par défaut non trouvé"));
    }
}
