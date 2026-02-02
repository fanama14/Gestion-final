package com.gestion.controller;

import com.gestion.entity.Utilisateur;
import com.gestion.service.RoleService;
import com.gestion.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final RoleService roleService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.findAll());
        return "utilisateurs/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        model.addAttribute("roles", roleService.findAll());
        return "utilisateurs/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Utilisateur utilisateur = utilisateurService.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("utilisateur", utilisateur);
        model.addAttribute("roles", roleService.findAll());
        return "utilisateurs/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Utilisateur utilisateur, RedirectAttributes redirectAttributes) {
        if (utilisateur.getId() == null) {
            utilisateurService.save(utilisateur);
        } else {
            utilisateurService.update(utilisateur);
        }
        redirectAttributes.addFlashAttribute("success", "Utilisateur enregistré avec succès");
        return "redirect:/utilisateurs";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        utilisateurService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé avec succès");
        return "redirect:/utilisateurs";
    }

    @GetMapping("/toggle/{id}")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        utilisateurService.findById(id).ifPresent(user -> {
            user.setEstActif(!Boolean.TRUE.equals(user.getEstActif()));
            utilisateurService.update(user);
        });
        redirectAttributes.addFlashAttribute("success", "Statut modifié avec succès");
        return "redirect:/utilisateurs";
    }
}
