package com.gestion.controller;

import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ProduitService produitService;
    private final StockService stockService;
    private final ClientService clientService;
    private final FournisseurService fournisseurService;
    private final DemandeAchatService demandeAchatService;
    private final BonCommandeService bonCommandeService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalProduits", produitService.count());
        model.addAttribute("totalClients", clientService.count());
        model.addAttribute("totalFournisseurs", fournisseurService.count());
        model.addAttribute("totalCommandes", bonCommandeService.count());
        model.addAttribute("demandesEnAttente", demandeAchatService.countByStatut(1));
        
        model.addAttribute("dernieresCommandes", bonCommandeService.findAll().stream().limit(5).toList());
        model.addAttribute("dernieresDemandes", demandeAchatService.findAll().stream().limit(5).toList());

        return "dashboard";
    }
}
