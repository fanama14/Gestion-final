package com.gestion.controller;

import com.gestion.entity.Produit;
import com.gestion.service.ProduitService;
import com.gestion.service.UniteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produits")
@RequiredArgsConstructor
public class ProduitController {

    private final ProduitService produitService;
    private final UniteService uniteService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("produits", produitService.findAll());
        return "produits/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("produit", new Produit());
        model.addAttribute("unites", uniteService.findAll());
        return "produits/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Produit produit = produitService.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
        model.addAttribute("produit", produit);
        model.addAttribute("unites", uniteService.findAll());
        return "produits/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Produit produit, 
                       @RequestParam(name = "unite.id", required = false) Long uniteId,
                       RedirectAttributes redirectAttributes) {
        if (uniteId != null) {
            uniteService.findById(uniteId).ifPresent(produit::setUnite);
        }
        produitService.save(produit);
        redirectAttributes.addFlashAttribute("success", "Produit enregistré avec succès");
        return "redirect:/produits";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        produitService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Produit supprimé avec succès");
        return "redirect:/produits";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Produit produit = produitService.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
        model.addAttribute("produit", produit);
        return "produits/view";
    }
}
