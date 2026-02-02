package com.gestion.controller;

import com.gestion.entity.Utilisateur;
import com.gestion.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurService utilisateurService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Utilisateur utilisateur, RedirectAttributes redirectAttributes) {
        if (utilisateurService.existsByEmail(utilisateur.getEmail())) {
            redirectAttributes.addFlashAttribute("error", "Cet email est déjà utilisé");
            return "redirect:/register";
        }

        utilisateur.setEstActif(true);
        utilisateurService.save(utilisateur);

        redirectAttributes.addFlashAttribute("success", "Compte créé avec succès. Vous pouvez vous connecter.");
        return "redirect:/login";
    }
}
