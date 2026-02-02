package com.gestion.controller;

import com.gestion.entity.Article;
import com.gestion.service.ArticleService;
import com.gestion.service.FournisseurService;
import com.gestion.repository.FournisseurArticlePrixRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final FournisseurService fournisseurService;
    private final FournisseurArticlePrixRepository fournisseurArticlePrixRepository;

    @GetMapping
    public String list(@RequestParam(required = false) Long fournisseurId, Model model) {
        List<Article> articles;
        
        if (fournisseurId != null) {
            // Filtrer par fournisseur et articles ayant un prix
            articles = articleService.findAll().stream()
                .filter(article -> article.getFournisseursPrix() != null && 
                    article.getFournisseursPrix().stream()
                        .anyMatch(prix -> prix.getFournisseur().getId().equals(fournisseurId) && 
                                        Boolean.TRUE.equals(prix.getEstActif())))
                .collect(Collectors.toList());
        } else {
            // Tous les articles qui ont au moins un prix actif
            articles = articleService.findAll().stream()
                .filter(article -> article.getFournisseursPrix() != null && 
                    article.getFournisseursPrix().stream()
                        .anyMatch(prix -> Boolean.TRUE.equals(prix.getEstActif())))
                .collect(Collectors.toList());
        }
        
        model.addAttribute("articles", articles);
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        model.addAttribute("fournisseurId", fournisseurId);
        return "articles/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("article", new Article());
        return "articles/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Article article = articleService.findById(id)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        model.addAttribute("article", article);
        return "articles/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Article article, RedirectAttributes redirectAttributes) {
        articleService.save(article);
        redirectAttributes.addFlashAttribute("success", "Article enregistré avec succès");
        return "redirect:/articles";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        articleService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Article supprimé avec succès");
        return "redirect:/articles";
    }
}
