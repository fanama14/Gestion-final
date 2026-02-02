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
@RequestMapping("/depots")
@RequiredArgsConstructor
public class DepotController {

    private final DepotService depotService;
    private final SiteService siteService;
    private final EmplacementService emplacementService;

    @GetMapping
    public String list(Model model) {
        List<Depot> depots = depotService.findAll();
        model.addAttribute("depots", depotService.toDtoList(depots));
        model.addAttribute("totalDepots", depotService.count());
        model.addAttribute("depotsActifs", depotService.countActifs());
        model.addAttribute("totalEmplacements", emplacementService.count());
        return "depots/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("depot", new Depot());
        model.addAttribute("sites", siteService.findAll());
        return "depots/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Depot depot = depotService.findById(id)
                .orElseThrow(() -> new RuntimeException("Depot non trouve"));
        model.addAttribute("depot", depot);
        model.addAttribute("sites", siteService.findAll());
        return "depots/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Depot depot, 
                       @RequestParam(required = false) Long siteId,
                       RedirectAttributes redirectAttributes) {
        // Gérer le site
        if (siteId != null) {
            siteService.findById(siteId).ifPresent(depot::setSite);
        } else {
            depot.setSite(null);
        }
        
        depotService.save(depot);
        redirectAttributes.addFlashAttribute("success", "Dépôt enregistré avec succès");
        return "redirect:/depots";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        depotService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Depot supprime avec succes");
        return "redirect:/depots";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Depot depot = depotService.findById(id)
                .orElseThrow(() -> new RuntimeException("Depot non trouve"));
        model.addAttribute("depot", depotService.toDto(depot));
        model.addAttribute("depotEntity", depot);
        model.addAttribute("emplacements", emplacementService.toDtoList(
                emplacementService.findByDepot(id)));
        return "depots/view";
    }
}
