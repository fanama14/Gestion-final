package com.gestion.controller;

import com.gestion.entity.BonCommande;
import com.gestion.entity.BonReception;
import com.gestion.entity.BonReceptionDetail;
import com.gestion.entity.BonReceptionHistorique;
import com.gestion.entity.Utilisateur;
import com.gestion.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.ArrayList;

import com.gestion.dto.*;
import com.gestion.entity.Stock;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des bons de réception
 * Permet la création automatique des lots et stocks à la réception
 */
@Controller
@RequestMapping("/bon-reception")
@RequiredArgsConstructor
@Slf4j
public class BonReceptionController {

    private final BonReceptionService bonReceptionService;
    private final BonCommandeService bonCommandeService;
    private final ArticleService articleService;
    private final UtilisateurService utilisateurService;
    private final ProduitService produitService;
    private final EmplacementService emplacementService;
    private final DepotService depotService;

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long bonCommandeId, Model model) {
        BonReception reception = new BonReception();
        
        if (bonCommandeId != null) {
            bonCommandeService.findById(bonCommandeId).ifPresent(reception::setBonCommande);
        }
        
        model.addAttribute("reception", reception);
        model.addAttribute("bonCommandes", bonCommandeService.findByStatut(2)); // BCs validés
        model.addAttribute("articles", articleService.findAll());
        return "bon-reception/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Réception non trouvée"));
        
        model.addAttribute("reception", reception);
        model.addAttribute("bonCommandes", bonCommandeService.findByStatut(2));
        model.addAttribute("articles", articleService.findAll());
        return "bon-reception/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute BonReception reception, 
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            reception.setUtilisateur(utilisateur);
            bonReceptionService.save(reception);
            
            redirectAttributes.addFlashAttribute("success", "Réception enregistrée avec succès");
            return "redirect:/bon-reception";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/new";
        }
    }

    @GetMapping("/{id}")
    public String redirectToView(@PathVariable Long id) {
        return "redirect:/bon-reception/view/" + id;
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Réception non trouvée"));
        
        // Vérifier les écarts (nouvelle version avec EcartDto)
        List<EcartDto> ecarts = bonReceptionService.verifierEcarts(id);
        
        // Récupérer l'historique
        List<BonReceptionHistorique> historique = bonReceptionService.getHistorique(id);
        
        model.addAttribute("bonReception", reception);
        model.addAttribute("ecarts", ecarts);
        model.addAttribute("historique", historique);
        return "bon-reception/view";
    }

    @GetMapping("/preparer/{id}")
    public String showPreparerForm(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        // Vérifier que le statut est "En attente"
        if (!"En attente".equals(reception.getStatut())) {
            throw new RuntimeException("Ce bon de réception doit être en statut 'En attente' pour être préparé");
        }

        // Préparer le DTO avec les détails
        PreparerBonReceptionDto dto = PreparerBonReceptionDto.builder()
                .bonReceptionId(id)
                .lignes(new ArrayList<>())
                .build();

        // Ajouter chaque détail du bon
        if (reception.getDetails() != null) {
            for (BonReceptionDetail detail : reception.getDetails()) {
                PreparerBonReceptionDto.LignePreparationDto lignePrepara = PreparerBonReceptionDto.LignePreparationDto.builder()
                        .articleId(detail.getArticle() != null ? detail.getArticle().getId() : null)
                        .articleLibelle(detail.getArticle() != null ? detail.getArticle().getLibelle() : "N/A")
                        .quantite(detail.getQuantite())
                        .quantiteCommandee(detail.getQuantite())  // Quantité du BC
                        .quantiteRecue(detail.getQuantite())      // Pré-rempli avec quantité BC
                        .build();
                dto.getLignes().add(lignePrepara);
            }
        }

        model.addAttribute("dto", dto);
        model.addAttribute("bonReception", reception);
        model.addAttribute("depots", depotService.findAll());
        return "bon-reception/preparer";
    }

    @PostMapping("/preparer/{id}")
    public String preparer(@PathVariable Long id,
                           @ModelAttribute PreparerBonReceptionDto dto,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            bonReceptionService.genererLotsEtStocks(id, dto, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Lots et stocks générés avec succès");

            return "redirect:/bon-reception/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/preparer/" + id;
        }
    }

    @PostMapping("/valider/{id}")
    public String valider(@PathVariable Long id, 
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            bonReceptionService.validerReception(id, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Réception validée avec succès");
            
            return "redirect:/bon-reception/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/view/" + id;
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bonReceptionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Réception supprimée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression");
        }
        return "redirect:/bon-reception";
    }

    // ============== GESTION DES ÉCARTS ==============

    /**
     * Affiche le formulaire de contestation
     */
    @GetMapping("/contester/{id}")
    public String showContesterForm(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));
        
        List<EcartDto> ecarts = bonReceptionService.verifierEcarts(id);
        
        model.addAttribute("bonReception", reception);
        model.addAttribute("ecarts", ecarts);
        model.addAttribute("dto", new ContesterReceptionDto());
        return "bon-reception/contester";
    }

    /**
     * Conteste un bon de réception
     */
    @PostMapping("/contester/{id}")
    public String contester(@PathVariable Long id,
                            @Valid @ModelAttribute ContesterReceptionDto dto,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            bonReceptionService.contesterReception(id, dto, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de réception contesté");
            
            return "redirect:/bon-reception/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/contester/" + id;
        }
    }

    /**
     * Affiche le formulaire d'annulation
     */
    @GetMapping("/annuler/{id}")
    public String showAnnulerForm(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));
        
        model.addAttribute("bonReception", reception);
        model.addAttribute("dto", new AnnulerReceptionDto());
        return "bon-reception/annuler";
    }

    /**
     * Annule un bon de réception
     */
    @PostMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id,
                          @Valid @ModelAttribute AnnulerReceptionDto dto,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            bonReceptionService.annulerReception(id, dto, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Bon de réception annulé");
            
            return "redirect:/bon-reception";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/annuler/" + id;
        }
    }

    /**
     * Affiche le formulaire d'acceptation partielle
     */
    @GetMapping("/accepter-partiel/{id}")
    public String showAccepterPartielForm(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));
        
        List<EcartDto> ecarts = bonReceptionService.verifierEcarts(id);
        
        model.addAttribute("bonReception", reception);
        model.addAttribute("ecarts", ecarts);
        model.addAttribute("dto", new AccepterReceptionPartielleDto());
        return "bon-reception/accepter-partiel";
    }

    /**
     * Accepte partiellement un bon de réception contesté
     */
    @PostMapping("/accepter-partiel/{id}")
    public String accepterPartiel(@PathVariable Long id,
                                   @RequestParam(name = "adapterPrix", defaultValue = "false") boolean adapterPrix,
                                   @RequestParam(name = "nouveauMontant", required = false) BigDecimal nouveauMontant,
                                   @RequestParam(name = "commentaire", required = false) String commentaire,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        // Construire le DTO
        AccepterReceptionPartielleDto dto = AccepterReceptionPartielleDto.builder()
                .adapterPrix(adapterPrix)
                .nouveauMontant(nouveauMontant)
                .commentaire(commentaire)
                .build();
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Accepter partiellement (passe de Contesté → Préparé)
            bonReceptionService.accepterReceptionPartielle(id, dto, utilisateur);
            
            // Maintenant valider pour générer les lots et stocks (Préparé → Validé)
            bonReceptionService.validerReception(id, utilisateur);
            
            redirectAttributes.addFlashAttribute("success", "Réception partielle acceptée et validée");
            
            return "redirect:/bon-reception/view/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/accepter-partiel/" + id;
        }
    }

    /**
     * Affiche le formulaire de création de BC correctif
     */
    @GetMapping("/creer-bc-correctif/{id}")
    public String showCreerBcCorrectifForm(@PathVariable Long id, Model model) {
        BonReception reception = bonReceptionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));
        
        List<EcartDto> ecarts = bonReceptionService.verifierEcarts(id);
        
        // Filtrer seulement les écarts MANQUANTS
        List<EcartDto> ecartsManquants = ecarts.stream()
                .filter(e -> "MANQUANT".equals(e.getType()))
                .toList();
        
        CreerBonCommandeCorrectifDto dto = CreerBonCommandeCorrectifDto.builder()
                .bonReceptionId(id)
                .bonCommandeParentId(reception.getBonCommande().getId())
                .build();
        
        model.addAttribute("bonReception", reception);
        model.addAttribute("manquants", ecartsManquants);
        model.addAttribute("dto", dto);
        model.addAttribute("montantBcOriginal", reception.getBonCommande().getMontant());
        return "bon-reception/creer-bc-correctif";
    }

    /**
     * Crée un bon de commande correctif pour articles manquants
     */
    @PostMapping("/creer-bc-correctif/{id}")
    public String creerBcCorrectif(@PathVariable Long id,
                                    @RequestParam(name = "montantBcOriginal", required = false) BigDecimal montantBcOriginal,
                                    @RequestParam(name = "commentaire", required = false) String commentaire,
                                    @ModelAttribute CreerBonCommandeCorrectifDto dto,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            dto.setBonReceptionId(id);
            dto.setMontantBcOriginal(montantBcOriginal);
            dto.setCommentaire(commentaire);
            BonCommande bcCorrectif = bonReceptionService.creerBonCommandeCorrectif(id, dto, utilisateur);
            
            // Valider la réception avec les quantités partielles
            BonReception reception = bonReceptionService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));
            bonReceptionService.validerReception(id, utilisateur);
            
            redirectAttributes.addFlashAttribute("success", 
                "BC correctif #" + bcCorrectif.getId() + " créé. Réception validée avec quantités partielles.");
            
            return "redirect:/bons-commande/view/" + bcCorrectif.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/bon-reception/creer-bc-correctif/" + id;
        }
    }

    /**
     * Liste des bons de réception contestés
     */
    @GetMapping("/contestations")
    public String listeContestations(Model model) {
        List<BonReception> receptionsContestees = bonReceptionService.getReceptionsContestees();
        model.addAttribute("receptions", receptionsContestees);
        model.addAttribute("nombreContestations", receptionsContestees.size());
        return "bon-reception/contestations";
    }

    

    /**
     * Liste des bons de réception
     */
    @GetMapping
    public String list(@RequestParam(required = false) String bonCommandeId,
                      @RequestParam(required = false) String dateDebut,
                      @RequestParam(required = false) String dateFin,
                      @RequestParam(required = false) String statut,
                      @RequestParam(required = false, defaultValue = "date_desc") String orderBy,
                      @RequestParam(required = false, defaultValue = "0") int page,
                      @RequestParam(required = false, defaultValue = "10") int size,
                      Model model) {
        
        // Convertir les chaînes vides en null
        Long bonCommandeIdLong = null;
        if (bonCommandeId != null && !bonCommandeId.trim().isEmpty()) {
            try {
                bonCommandeIdLong = Long.parseLong(bonCommandeId);
            } catch (NumberFormatException e) {
                // Ignore invalid number
            }
        }
        
        if (dateDebut != null && dateDebut.trim().isEmpty()) {
            dateDebut = null;
        }
        if (dateFin != null && dateFin.trim().isEmpty()) {
            dateFin = null;
        }
        if (statut != null && statut.trim().isEmpty()) {
            statut = null;
        }
        
        // Créer le Pageable
        Pageable pageable = PageRequest.of(page, size);
        
        Page<BonReception> receptionsPage = bonReceptionService.findWithFilters(
            bonCommandeIdLong, dateDebut, dateFin, statut, orderBy, pageable);
        
        model.addAttribute("bonReceptions", bonReceptionService.toDtoList(receptionsPage.getContent()));
        model.addAttribute("page", receptionsPage);
        
        // Données pour les dropdowns de filtres
        model.addAttribute("bonCommandes", bonCommandeService.findAll());
        
        // Valeurs des filtres pour pré-remplir le formulaire
        model.addAttribute("filterBonCommandeId", bonCommandeId);
        model.addAttribute("filterDateDebut", dateDebut);
        model.addAttribute("filterDateFin", dateFin);
        model.addAttribute("filterStatut", statut);
        model.addAttribute("orderBy", orderBy);
        model.addAttribute("size", size);
        
        return "bon-reception/list";
    }

    /**
     * Formulaire de création d'un bon de réception
     */
    @GetMapping("/nouveau")
    public String showCreateForm(Model model) {
        model.addAttribute("dto", new BonReceptionCreateDto());
        model.addAttribute("bonCommandes", bonCommandeService.findByStatut(2)); // Validées
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("emplacements", emplacementService.findAll());
        return "bon-reception/form";
    }

    /**
     * Formulaire de création à partir d'une commande
     */
    @GetMapping("/nouveau/{bonCommandeId}")
    public String showCreateFormFromCommande(@PathVariable Long bonCommandeId, Model model) {
        BonReceptionCreateDto dto = new BonReceptionCreateDto();
        dto.setBonCommandeId(bonCommandeId);
        
        model.addAttribute("dto", dto);
        model.addAttribute("bonCommande", bonCommandeService.findById(bonCommandeId).orElse(null));
        model.addAttribute("produits", produitService.findAllActifs());
        model.addAttribute("emplacements", emplacementService.findAll());
        return "bon-reception/form";
    }

    /**
     * Création d'un bon de réception (formulaire web)
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("dto") BonReceptionCreateDto dto,
                         BindingResult result,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("bonCommandes", bonCommandeService.findByStatut(2));
            model.addAttribute("produits", produitService.findAllActifs());
            model.addAttribute("emplacements", emplacementService.findAll());
            return "bon-reception/form";
        }

        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            BonReception bonReception = bonReceptionService.creerBonReception(dto, utilisateur.getId());
            
            redirectAttributes.addFlashAttribute("success", 
                    "Bon de réception créé avec succès. Lots et stocks générés automatiquement.");
            return "redirect:/bon-reception/" + bonReception.getId();
        } catch (Exception e) {
            log.error("Erreur création bon de réception", e);
            redirectAttributes.addFlashAttribute("error", 
                    "Erreur lors de la création: " + e.getMessage());
            return "redirect:/bon-reception/nouveau";
        }
    }

    // ============== API REST ==============

    /**
     * Création d'un bon de réception (API REST)
     */
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<?> createApi(@Valid @RequestBody BonReceptionCreateDto dto,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            BonReception bonReception = bonReceptionService.creerBonReception(dto, utilisateur.getId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Bon de réception créé avec succès");
            response.put("bonReceptionId", bonReception.getId());
            response.put("bonReception", bonReceptionService.toDto(bonReception));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Erreur API création bon de réception", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Réception rapide d'un produit (API REST)
     * Crée automatiquement un lot et un stock pour un produit donné
     */
    @PostMapping("/api/reception-rapide")
    @ResponseBody
    public ResponseEntity<?> receptionRapide(
            @RequestParam Long produitId,
            @RequestParam Integer quantite,
            @RequestParam(required = false) BigDecimal prixUnitaire,
            @RequestParam(required = false) String dateDlc,
            @RequestParam(required = false) String dateDluo,
            @RequestParam(required = false) Long emplacementId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            LocalDate dlc = dateDlc != null && !dateDlc.isEmpty() ? LocalDate.parse(dateDlc) : null;
            LocalDate dluo = dateDluo != null && !dateDluo.isEmpty() ? LocalDate.parse(dateDluo) : null;
            
            Stock stock = bonReceptionService.receptionRapide(
                    produitId, quantite, prixUnitaire, dlc, dluo, emplacementId, utilisateur.getId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Réception rapide effectuée");
            response.put("stockId", stock.getId());
            response.put("lotNumero", stock.getCodeLot());
            response.put("quantite", stock.getQuantite());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Erreur réception rapide", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Liste des bons de réception (API REST)
     */
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<BonReceptionDto>> listApi() {
        List<BonReception> bonReceptions = bonReceptionService.findAll();
        return ResponseEntity.ok(bonReceptionService.toDtoList(bonReceptions));
    }

    /**
     * Détail d'un bon de réception (API REST)
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<?> getByIdApi(@PathVariable Long id) {
        Optional<BonReception> bonReception = bonReceptionService.findById(id);
        if (bonReception.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bonReceptionService.toDto(bonReception.get()));
    }

    /**
     * Bons de réception d'une commande (API REST)
     */
    @GetMapping("/api/commande/{bonCommandeId}")
    @ResponseBody
    public ResponseEntity<List<BonReceptionDto>> getByCommandeApi(@PathVariable Long bonCommandeId) {
        List<BonReception> bonReceptions = bonReceptionService.findByBonCommande(bonCommandeId);
        return ResponseEntity.ok(bonReceptionService.toDtoList(bonReceptions));
    }
}
