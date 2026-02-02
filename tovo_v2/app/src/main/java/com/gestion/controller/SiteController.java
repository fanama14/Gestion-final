package com.gestion.controller;

import com.gestion.entity.Site;
import com.gestion.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/sites")
@RequiredArgsConstructor
public class SiteController {

    private final SiteService siteService;

    @GetMapping
    public String list(Model model) {
        List<Site> sites = siteService.findAll();
        model.addAttribute("sites", sites);
        return "sites/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("site", new Site());
        return "sites/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Site site = siteService.findById(id)
                .orElseThrow(() -> new RuntimeException("Site non trouvé"));
        model.addAttribute("site", site);
        return "sites/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Site site, RedirectAttributes redirectAttributes) {
        siteService.save(site);
        redirectAttributes.addFlashAttribute("success", "Site enregistré avec succès");
        return "redirect:/sites";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            siteService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Site supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer ce site: " + e.getMessage());
        }
        return "redirect:/sites";
    }

    // API pour chargement dynamique
    @GetMapping("/api/all")
    @ResponseBody
    public List<Site> getAllApi() {
        return siteService.findAll();
    }
}
