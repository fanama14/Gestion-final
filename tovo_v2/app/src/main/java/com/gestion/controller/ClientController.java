package com.gestion.controller;

import com.gestion.entity.Client;
import com.gestion.service.ClientService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String nom,
                       @RequestParam(required = false) String prenom,
                       @RequestParam(required = false) String telephone,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size) {

        List<Client> all = clientService.findAll();
        var stream = all.stream();

        if (nom != null && !nom.isEmpty()) {
            String lower = nom.toLowerCase();
            stream = stream.filter(c -> c.getNom() != null && c.getNom().toLowerCase().contains(lower));
        }
        if (prenom != null && !prenom.isEmpty()) {
            String lower = prenom.toLowerCase();
            stream = stream.filter(c -> c.getPrenom() != null && c.getPrenom().toLowerCase().contains(lower));
        }
        if (telephone != null && !telephone.isEmpty()) {
            String lower = telephone.toLowerCase();
            stream = stream.filter(c -> c.getTelephone() != null && c.getTelephone().toLowerCase().contains(lower));
        }

        List<Client> filtered = stream
                .sorted(java.util.Comparator.comparing(Client::getId))
                .collect(Collectors.toList());

        int total = filtered.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<Client> pageList = new java.util.ArrayList<>();
        if (fromIndex < total) {
            pageList = filtered.subList(fromIndex, toIndex);
        }

        model.addAttribute("clients", pageList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);
        model.addAttribute("filterNom", nom);
        model.addAttribute("filterPrenom", prenom);
        model.addAttribute("filterTelephone", telephone);

        return "clients/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("client", new Client());
        return "clients/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Client client = clientService.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        model.addAttribute("client", client);
        return "clients/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Client client, RedirectAttributes redirectAttributes) {
        clientService.save(client);
        redirectAttributes.addFlashAttribute("success", "Client enregistré avec succès");
        return "redirect:/clients";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clientService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Client supprimé avec succès");
        return "redirect:/clients";
    }
}
