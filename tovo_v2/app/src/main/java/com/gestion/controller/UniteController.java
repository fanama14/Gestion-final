package com.gestion.controller;

import com.gestion.entity.Unite;
import com.gestion.service.UniteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/unites")
@RequiredArgsConstructor
public class UniteController {

    private final UniteService uniteService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("unites", uniteService.findAll());
        return "unites/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("unite", new Unite());
        return "unites/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Unite unite = uniteService.findById(id)
                .orElseThrow(() -> new RuntimeException("Unité non trouvée"));
        model.addAttribute("unite", unite);
        return "unites/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Unite unite, RedirectAttributes redirectAttributes) {
        uniteService.save(unite);
        redirectAttributes.addFlashAttribute("success", "Unité enregistrée avec succès");
        return "redirect:/unites";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        uniteService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Unité supprimée avec succès");
        return "redirect:/unites";
    }
}
