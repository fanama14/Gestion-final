package com.gestion.controller;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/emplacements")
@RequiredArgsConstructor
public class EmplacementController {

    private final EmplacementService emplacementService;
    private final DepotService depotService;
    private final StockService stockService;

    @GetMapping
    public String list(Model model, 
                       @RequestParam(required = false) Long depotId,
                       @RequestParam(required = false) String type) {
        List<Emplacement> emplacements;
        String titre = "Gestion des emplacements";
        
        if (depotId != null && type != null && !type.isEmpty()) {
            emplacements = emplacementService.findByDepotAndType(depotId, type);
            Depot depot = depotService.findById(depotId).orElse(null);
            titre = "Emplacements - " + (depot != null ? depot.getNom() : "") + " (" + type + ")";
        } else if (depotId != null) {
            emplacements = emplacementService.findByDepot(depotId);
            Depot depot = depotService.findById(depotId).orElse(null);
            titre = "Emplacements - " + (depot != null ? depot.getNom() : "");
        } else if (type != null && !type.isEmpty()) {
            emplacements = emplacementService.findByType(type);
            titre = "Emplacements - Type: " + type;
        } else {
            emplacements = emplacementService.findAll();
        }

        model.addAttribute("emplacements", emplacementService.toDtoList(emplacements));
        model.addAttribute("titre", titre);
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("depotId", depotId);
        model.addAttribute("type", type);
        return "emplacements/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model, @RequestParam(required = false) Long depotId) {
        Emplacement emplacement = new Emplacement();
        if (depotId != null) {
            depotService.findById(depotId).ifPresent(emplacement::setDepot);
        }
        model.addAttribute("emplacement", emplacement);
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("typesEmplacement", List.of("STOCKAGE", "RECEPTION", "EXPEDITION", "QUARANTAINE"));
        return "emplacements/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Emplacement emplacement = emplacementService.findById(id)
                .orElseThrow(() -> new RuntimeException("Emplacement non trouve"));
        model.addAttribute("emplacement", emplacement);
        model.addAttribute("depots", depotService.findActifs());
        model.addAttribute("typesEmplacement", List.of("STOCKAGE", "RECEPTION", "EXPEDITION", "QUARANTAINE"));
        return "emplacements/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Emplacement emplacement,
                       @RequestParam(name = "depot.id", required = false) Long depotId,
                       RedirectAttributes redirectAttributes) {
        // Gérer le depot
        if (depotId != null) {
            depotService.findById(depotId).ifPresent(emplacement::setDepot);
        }
        
        emplacementService.save(emplacement);
        redirectAttributes.addFlashAttribute("success", "Emplacement enregistré avec succès");
        return "redirect:/emplacements";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        emplacementService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Emplacement supprime avec succes");
        return "redirect:/emplacements";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Emplacement emplacement = emplacementService.findById(id)
                .orElseThrow(() -> new RuntimeException("Emplacement non trouve"));
        model.addAttribute("emplacement", emplacementService.toDto(emplacement));
        model.addAttribute("emplacementEntity", emplacement);
        model.addAttribute("stocks", stockService.toDtoList(
                stockService.findByEmplacement(id)));
        return "emplacements/view";
    }

    // API pour chargement dynamique
    @GetMapping("/api/by-depot/{depotId}")
    @ResponseBody
    public List<EmplacementDto> getByDepot(@PathVariable Long depotId) {
        return emplacementService.toDtoList(emplacementService.findByDepotActifs(depotId));
    }
}
