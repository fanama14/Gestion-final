package com.gestion.controller;

import com.gestion.entity.Fournisseur;
import com.gestion.service.FournisseurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fournisseurs")
@RequiredArgsConstructor
public class FournisseurController {

    private final FournisseurService fournisseurService;

    @GetMapping
    public String list(@RequestParam(required = false) String libelle,
                      @RequestParam(required = false, defaultValue = "0") int page,
                      @RequestParam(required = false, defaultValue = "10") int size,
                      Model model) {
        
        // Convertir les chaînes vides en null
        if (libelle != null && libelle.trim().isEmpty()) {
            libelle = null;
        }
        
        // Créer le Pageable
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Fournisseur> fournisseursPage = fournisseurService.findWithFilters(libelle, pageable);
        
        model.addAttribute("fournisseurs", fournisseursPage.getContent());
        model.addAttribute("page", fournisseursPage);
        model.addAttribute("filterLibelle", libelle);
        model.addAttribute("size", size);
        
        return "fournisseurs/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        return "fournisseurs/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Fournisseur fournisseur = fournisseurService.findById(id)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));
        model.addAttribute("fournisseur", fournisseur);
        return "fournisseurs/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Fournisseur fournisseur, RedirectAttributes redirectAttributes) {
        fournisseurService.save(fournisseur);
        redirectAttributes.addFlashAttribute("success", "Fournisseur enregistré avec succès");
        return "redirect:/fournisseurs";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        fournisseurService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Fournisseur supprimé avec succès");
        return "redirect:/fournisseurs";
    }
}
