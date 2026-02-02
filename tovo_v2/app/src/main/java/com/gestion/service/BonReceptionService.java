package com.gestion.service;

import com.gestion.entity.*;

import lombok.RequiredArgsConstructor;
import com.gestion.dto.*;
import com.gestion.dto.BonReceptionCreateDto.LigneReceptionDto;
import com.gestion.dto.BonReceptionDto.BonReceptionDetailDto;
import com.gestion.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service de gestion des bons de réception
 * Gère la création automatique des lots et stocks à la réception de marchandises
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BonReceptionService {

    private final BonReceptionRepository bonReceptionRepository;
    private final BonReceptionHistoriqueRepository bonReceptionHistoriqueRepository;
    private final BonCommandeService bonCommandeService;
    private final ArticleService articleService;
    private final ProduitService produitService;
    private final LotService lotService;
    private final StockService stockService;
    private final EmplacementService emplacementService;
    private final UtilisateurService utilisateurService;
    private final MouvementStockService mouvementStockService;
    private final StockNotificationService stockNotificationService;
    private final StockRepository stockRepository;
    private final LotRepository lotRepository;
    private final MvtStockTypeRepository mvtStockTypeRepository;
    private final MvtStockRepository mvtStockRepository;
    private final EmplacementStockRepository emplacementStockRepository;
    private final BonCommandeRepository bonCommandeRepository;
    private final FournisseurArticlePrixRepository fournisseurArticlePrixRepository;

    /**
     * Trouve tous les bons de réception
     */
    public List<BonReception> findAll() {
        return bonReceptionRepository.findAll();
    }
    
    public Page<BonReception> findWithFilters(Long bonCommandeId, String dateDebut, String dateFin, 
                                              String statut, String orderBy, Pageable pageable) {
        return bonReceptionRepository.findWithFilters(bonCommandeId, dateDebut, dateFin, statut, orderBy, pageable);
    }

    /**
     * Trouve un bon de réception par ID
     */
    public Optional<BonReception> findById(Long id) {
        return bonReceptionRepository.findById(id);
    }

    /**
     * Trouve les bons de réception d'une commande
     */
    public List<BonReception> findByBonCommande(Long bonCommandeId) {
        return bonReceptionRepository.findByBonCommandeId(bonCommandeId);
    }

    public BonReception save(BonReception bonReception) {
        if (bonReception.getId() == null) {
            bonReception.setDateCreation(LocalDate.now());
            bonReception.setStatut("En attente");
        }
        return bonReceptionRepository.save(bonReception);
    }

    /**
     * Valide la réception et crée les mouvements de stock
     * Transition: Préparé → Validé
     */
    public BonReception validerReception(Long id, Utilisateur validateur) {
        BonReception reception = bonReceptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        if (!"Préparé".equals(reception.getStatut())) {
            throw new RuntimeException("Ce bon de réception doit être en statut 'Préparé' pour être validé");
        }

        // Créer les mouvements de stock pour chaque ligne (utilise quantiteRecue)
        if (reception.getDetails() != null) {
            for (BonReceptionDetail detail : reception.getDetails()) {
                creerMouvementStock(reception, detail, validateur);
            }
        }

        reception.setStatut("Validé");
        reception.setDateValidation(LocalDateTime.now());
        reception.setUtilisateurValidation(validateur);
        
        // Historiser
        ajouterHistorique(reception, validateur, "VALIDATION", "Préparé", "Validé", "Bon de réception validé");
        
        return bonReceptionRepository.save(reception);
    }

    /**
     * Crée un mouvement de stock d'entrée pour une ligne de réception
     * Crée automatiquement un Produit et un Stock si nécessaire (mapping Article -> Produit)
     * Utilise quantiteRecue pour le stock (pas quantiteCommandee)
     */
    private void creerMouvementStock(BonReception reception, BonReceptionDetail detail, Utilisateur utilisateur) {
        // Utiliser quantiteRecue si disponible, sinon quantite
        Integer quantite = detail.getQuantiteRecue() != null ? detail.getQuantiteRecue() : detail.getQuantite();
        
        if (quantite == null || quantite <= 0) {
            log.warn("Quantité invalide pour article {}, ignoré", detail.getArticle().getLibelle());
            return;
        }
        
        // Récupérer le type de mouvement "Entrée"
        MvtStockType typeEntree = mvtStockTypeRepository.findByLibelle("Entrée")
                .orElseGet(() -> {
                    MvtStockType newType = new MvtStockType();
                    newType.setLibelle("Entrée");
                    return mvtStockTypeRepository.save(newType);
                });

        // Récupérer ou créer le Produit correspondant à l'Article
        Produit produit = produitService.findOrCreateFromArticle(detail.getArticle());

        // Chercher un stock existant pour ce produit ou en créer un nouveau
        Stock stock = produit.getStocks() != null && !produit.getStocks().isEmpty() 
            ? produit.getStocks().get(0)
            : creerNouveauStock(produit);

        // Créer le mouvement de stock
        MvtStock mouvement = MvtStock.builder()
                .reference(genererRefMvtEntree())
                .dateCreation(LocalDate.now())
                .quantite(quantite)
                .stock(stock)
                .mvtStockType(typeEntree)
                .utilisateur(utilisateur)
                .build();

        mvtStockRepository.save(mouvement);
    }

    /**
     * Crée un nouveau stock pour un produit
     */
    private Stock creerNouveauStock(Produit produit) {
        Stock stock = Stock.builder()
                .produit(produit)
                .quantite(0)
                .codeLot("LOT-" + System.currentTimeMillis())
                .build();
        return stockRepository.save(stock);
    }

    /**
     * Compare les quantités reçues avec les quantités commandées
     * @return Liste des écarts détectés avec détails
     */
    public List<EcartDto> verifierEcarts(Long receptionId) {
        List<EcartDto> ecarts = new ArrayList<>();
        BonReception reception = findById(receptionId)
                .orElseThrow(() -> new RuntimeException("Réception non trouvée"));
        
        Fournisseur fournisseur = reception.getBonCommande().getFournisseur();

        if (reception.getDetails() != null) {
            for (BonReceptionDetail detail : reception.getDetails()) {
                Integer commandee = detail.getQuantiteCommandee();
                Integer recue = detail.getQuantiteRecue();
                
                if (recue != null && commandee != null && !recue.equals(commandee)) {
                    // Récupérer le prix unitaire actif pour cet article et ce fournisseur
                    List<FournisseurArticlePrix> prix = fournisseurArticlePrixRepository.findPrixActifs(
                            detail.getArticle().getId(), 
                            fournisseur.getId()
                    );
                    BigDecimal prixUnitaire = (prix != null && !prix.isEmpty()) 
                            ? prix.get(0).getMontant() 
                            : BigDecimal.ZERO;
                    
                    EcartDto ecart = EcartDto.builder()
                            .articleId(detail.getArticle().getId())
                            .articleLibelle(detail.getArticle().getLibelle())
                            .quantiteCommandee(commandee)
                            .quantiteRecue(recue)
                            .ecart(recue - commandee)
                            .type(recue > commandee ? "SURPLUS" : "MANQUANT")
                            .prixUnitaire(prixUnitaire)
                            .build();
                    ecarts.add(ecart);
                }
            }
        }
        
        return ecarts;
    }

    /**
     * Vérifie si un bon de réception a des écarts
     */
    public boolean hasEcarts(Long receptionId) {
        return !verifierEcarts(receptionId).isEmpty();
    }

    /**
     * Récupère tous les bons de réception contestés
     */
    public List<BonReception> getReceptionsContestees() {
        return bonReceptionRepository.findByStatutOrderByDateCreationDesc("Contesté");
    }

    /**
     * Compte le nombre de contestations en cours
     */
    public long countContestations() {
        return bonReceptionRepository.countByStatut("Contesté");
    }

    /**
     * Passe le bon de réception en statut "Contesté"
     * Transition: Préparé → Contesté
     */
    @Transactional
    public BonReception contesterReception(Long id, ContesterReceptionDto dto, Utilisateur utilisateur) {
        BonReception reception = bonReceptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        if (!"Préparé".equals(reception.getStatut())) {
            throw new RuntimeException("Seul un bon préparé peut être contesté");
        }

        // Vérifier qu'il y a bien des écarts
        List<EcartDto> ecarts = verifierEcarts(id);
        if (ecarts.isEmpty()) {
            throw new RuntimeException("Aucun écart détecté, impossible de contester");
        }

        String ancienStatut = reception.getStatut();
        reception.setStatut("Contesté");
        reception.setCommentaireLitige(dto.getCommentaire());
        
        // Historiser
        ajouterHistorique(reception, utilisateur, "CONTESTATION", ancienStatut, "Contesté", dto.getCommentaire());
        
        log.info("Bon de réception {} contesté par {}", id, utilisateur.getNom());
        
        return bonReceptionRepository.save(reception);
    }

    /**
     * Annule définitivement le bon de réception
     * Transition: Contesté → Annulé (ou Préparé → Annulé)
     */
    @Transactional
    public BonReception annulerReception(Long id, AnnulerReceptionDto dto, Utilisateur utilisateur) {
        BonReception reception = bonReceptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        if ("Validé".equals(reception.getStatut())) {
            throw new RuntimeException("Un bon validé ne peut pas être annulé");
        }

        String ancienStatut = reception.getStatut();
        reception.setStatut("Annulé");
        reception.setRaisonAnnulation(dto.getRaison());
        reception.setDateAnnulation(LocalDateTime.now());
        reception.setUtilisateurAnnulation(utilisateur);
        
        // Historiser
        ajouterHistorique(reception, utilisateur, "ANNULATION", ancienStatut, "Annulé", dto.getRaison());
        
        log.info("Bon de réception {} annulé par {}", id, utilisateur.getNom());
        
        return bonReceptionRepository.save(reception);
    }

    /**
     * Accepte la réception malgré les écarts
     * Transition: Contesté → Préparé (pour générer lots et stocks)
     * @param adapterPrix Si true, recalcule le montant du BC selon quantités reçues
     */
    @Transactional
    public BonReception accepterReceptionPartielle(Long id, AccepterReceptionPartielleDto dto, Utilisateur validateur) {
        BonReception reception = bonReceptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        if (!"Contesté".equals(reception.getStatut())) {
            throw new RuntimeException("Seul un bon contesté peut être accepté partiellement");
        }

        // Si adapter prix = true, utiliser le montant saisi par le magasinier
        if (dto.isAdapterPrix()) {
            if (dto.getNouveauMontant() == null) {
                throw new RuntimeException("Le nouveau montant doit être saisi");
            }
            
            BonCommande bc = reception.getBonCommande();
            BigDecimal ancienMontant = bc.getMontant();
            
            // Utiliser le montant saisi par le magasinier
            bc.setMontant(dto.getNouveauMontant());
            bonCommandeRepository.save(bc);
            
            // Historiser l'ajustement de prix
            ajouterHistorique(reception, validateur, "AJUSTEMENT_PRIX", "Contesté", "Contesté", 
                "Prix adapté manuellement: " + ancienMontant + " Ar → " + dto.getNouveauMontant() + " Ar");
            
            log.info("Prix BC {} adapté manuellement de {} Ar à {} Ar", bc.getId(), ancienMontant, dto.getNouveauMontant());
        }

        String ancienStatut = reception.getStatut();
        // Passer en statut "Préparé" pour permettre la génération de lots/stocks
        reception.setStatut("Préparé");
        
        // Ajouter historique
        String commentaire = dto.getCommentaire() != null ? dto.getCommentaire() : "";
        ajouterHistorique(reception, validateur, "ACCEPTATION_PARTIELLE", ancienStatut, "Préparé", 
            commentaire + " (Prix " + (dto.isAdapterPrix() ? "adapté" : "maintenu") + ")");
        
        log.info("Réception {} acceptée partiellement par {}", id, validateur.getNom());
        
        return bonReceptionRepository.save(reception);
    }

    /**
     * Crée un bon de commande correctif uniquement pour les articles MANQUANTS
     * Ce BC correctif sera lié au BC original
     */
    @Transactional
    public BonCommande creerBonCommandeCorrectif(Long receptionId, CreerBonCommandeCorrectifDto dto, Utilisateur createur) {
        BonReception reception = bonReceptionRepository.findById(receptionId)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        if (!"Contesté".equals(reception.getStatut())) {
            throw new RuntimeException("Seul un bon contesté peut générer un BC correctif");
        }

        BonCommande bcOriginal = reception.getBonCommande();
        DemandeAchat da = bcOriginal.getDemandeAchat();
        Fournisseur fournisseur = bcOriginal.getFournisseur();

        // Mettre à jour le montant du BC original si fourni
        if (dto.getMontantBcOriginal() != null) {
            BigDecimal ancienMontant = bcOriginal.getMontant();
            bcOriginal.setMontant(dto.getMontantBcOriginal());
            bonCommandeRepository.save(bcOriginal);
            
            ajouterHistorique(reception, createur, "AJUSTEMENT_MONTANT_BC", "Contesté", "Contesté",
                "Montant BC original ajusté: " + ancienMontant + " Ar → " + dto.getMontantBcOriginal() + " Ar");
            
            log.info("Montant BC original {} ajusté de {} Ar à {} Ar", bcOriginal.getId(), ancienMontant, dto.getMontantBcOriginal());
        }

        // Créer le nouveau BC correctif
        BonCommande bcCorrectif = BonCommande.builder()
                .fournisseur(bcOriginal.getFournisseur())
                .demandeAchat(da)
                .utilisateur(createur)
                .dateCreation(LocalDate.now())
                .statut(1) // En attente
                .bonCommandeParent(bcOriginal)
                .build();
        
        // Calculer montant du BC correctif
        BigDecimal montantTotal = BigDecimal.ZERO;
        
        // Ajouter lignes seulement pour les articles MANQUANTS sélectionnés
        if (dto.getArticleIds() != null && !dto.getArticleIds().isEmpty()) {
            for (int i = 0; i < dto.getArticleIds().size(); i++) {
                Long articleId = dto.getArticleIds().get(i);
                Integer quantiteManquante = (dto.getQuantites() != null && i < dto.getQuantites().size()) 
                    ? dto.getQuantites().get(i) 
                    : 0;
                
                if (quantiteManquante <= 0) {
                    continue;
                }
                
                // Récupérer le prix unitaire via le repository (même que verifierEcarts)
                List<FournisseurArticlePrix> prix = fournisseurArticlePrixRepository.findPrixActifs(
                        articleId, 
                        fournisseur.getId()
                );
                BigDecimal prixUnitaire = (prix != null && !prix.isEmpty()) 
                        ? prix.get(0).getMontant() 
                        : BigDecimal.ZERO;
                
                if (prixUnitaire.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal montantLigne = prixUnitaire.multiply(new BigDecimal(quantiteManquante));
                    montantTotal = montantTotal.add(montantLigne);
                }
            }
        }
        
        bcCorrectif.setMontant(montantTotal);
        bcCorrectif = bonCommandeRepository.save(bcCorrectif);
        
        // Historiser dans la réception
        ajouterHistorique(reception, createur, "BC_CORRECTIF_CREE", "Contesté", "Préparé", 
            "BC correctif N°" + bcCorrectif.getId() + " créé pour articles manquants. Montant: " + montantTotal + " Ar");
        
        // Passer la réception en "Préparé" puisque le manquant sera comblé
        reception.setStatut("Préparé");
        bonReceptionRepository.save(reception);
        
        log.info("BC correctif {} créé pour réception {} par {}", bcCorrectif.getId(), receptionId, createur.getNom());
        
        return bcCorrectif;
    }

    /**
     * Ajoute une entrée dans l'historique du bon de réception
     */
    private void ajouterHistorique(BonReception reception, Utilisateur utilisateur, 
                                    String action, String ancienStatut, String nouveauStatut, String commentaire) {
        BonReceptionHistorique historique = BonReceptionHistorique.builder()
                .bonReception(reception)
                .utilisateur(utilisateur)
                .action(action)
                .ancienStatut(ancienStatut)
                .nouveauStatut(nouveauStatut)
                .commentaire(commentaire)
                .build();
        
        bonReceptionHistoriqueRepository.save(historique);
    }

    /**
     * Récupère l'historique d'un bon de réception
     */
    public List<BonReceptionHistorique> getHistorique(Long receptionId) {
        return bonReceptionHistoriqueRepository.findByBonReceptionIdOrderByDateActionDesc(receptionId);
    }

    public void delete(Long id) {
        bonReceptionRepository.deleteById(id);
    }

    public long count() {
        return bonReceptionRepository.count();
    }

    /**
     * Crée automatiquement un bon de réception à partir d'un bon de commande.
     * Le bon de réception est initialisé en statut "En attente" et contient
     * une ligne par article demandé avec la quantité commandée.
     * Workflow: En attente → Préparé (après genererLotsEtStocks) → Validé
     */
    public BonReception createFromBonCommande(BonCommande commande, Utilisateur utilisateur) {
        if (commande == null) {
            throw new RuntimeException("Bon de commande invalide");
        }

        BonReception reception = BonReception.builder()
                .bonCommande(commande)
                .utilisateur(utilisateur)
                .dateCreation(LocalDate.now())
                .statut("En attente")
                .build();

        List<BonReceptionDetail> details = new ArrayList<>();
        if (commande.getDemandeAchat() != null && commande.getDemandeAchat().getLignes() != null) {
            for (DemandeAchatLigne ligne : commande.getDemandeAchat().getLignes()) {
                BonReceptionDetail detail = BonReceptionDetail.builder()
                        .article(ligne.getArticle())
                        .quantite(ligne.getQuantite())
                        .bonReception(reception)
                        .build();
                details.add(detail);
            }
        }

        reception.setDetails(details);
        return save(reception);
    }
    
    /**
     * Crée une réception pour un BC correctif en utilisant les articles du BR parent
     * Utilise les quantités du parent comme base
     */
    public BonReception createReceptionFromParentBonReception(BonCommande bcCorrectif, Utilisateur utilisateur) {
        if (bcCorrectif == null || !bcCorrectif.isCorrectif()) {
            throw new RuntimeException("BC invalide ou non correctif");
        }

        BonCommande bcParent = bcCorrectif.getBonCommandeParent();
        if (bcParent == null) {
            throw new RuntimeException("BC parent non trouvé");
        }

        BonReception receptionParent = bonReceptionRepository.findByBonCommande(bcParent)
                .orElseThrow(() -> new RuntimeException("Réception parent non trouvée"));

        // Créer la réception pour le BC correctif
        BonReception reception = BonReception.builder()
                .bonCommande(bcCorrectif)
                .utilisateur(utilisateur)
                .dateCreation(LocalDate.now())
                .statut("En attente")
                .build();

        List<BonReceptionDetail> details = new ArrayList<>();
        if (receptionParent.getDetails() != null) {
            for (BonReceptionDetail detailParent : receptionParent.getDetails()) {
                // Calculer la quantité manquante
                Integer quantiteManquante = 0;
                if (detailParent.getQuantiteCommandee() != null && detailParent.getQuantiteRecue() != null) {
                    quantiteManquante = detailParent.getQuantiteCommandee() - detailParent.getQuantiteRecue();
                }
                
                // Ne créer un detail que s'il y a une quantité manquante
                if (quantiteManquante > 0) {
                    BonReceptionDetail detail = BonReceptionDetail.builder()
                            .article(detailParent.getArticle())
                            .quantite(quantiteManquante)
                            .bonReception(reception)
                            .build();
                    details.add(detail);
                }
            }
        }

        reception.setDetails(details);
        return save(reception);
    }
    
    /**
     * Génère les lots et stocks automatiquement
     * Transition: En attente → Préparé
     * À appeler après avoir saisi les dates et emplacements via le formulaire
     */
    public BonReception genererLotsEtStocks(Long id, PreparerBonReceptionDto dto, Utilisateur utilisateur) {
        BonReception reception = bonReceptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        if (!"En attente".equals(reception.getStatut())) {
            throw new RuntimeException("Ce bon de réception doit être en statut 'En attente' pour générer les lots et stocks");
        }

        List<Lot> lotsGeneres = new ArrayList<>();
        List<Stock> stocksGeneres = new ArrayList<>();

        // Traiter chaque ligne de réception avec les infos enrichies
        if (reception.getDetails() != null) {
            for (int i = 0; i < reception.getDetails().size(); i++) {
                BonReceptionDetail detail = reception.getDetails().get(i);
                PreparerBonReceptionDto.LignePreparationDto lignePrepara = 
                    (i < dto.getLignes().size()) ? dto.getLignes().get(i) : null;

                if (detail.getArticle() != null && lignePrepara != null) {
                    // Mettre à jour les quantités commandées et reçues
                    detail.setQuantiteCommandee(lignePrepara.getQuantiteCommandee());
                    detail.setQuantiteRecue(lignePrepara.getQuantiteRecue());
                    
                    // Utiliser la quantité reçue pour le stock
                    Integer quantitePourStock = lignePrepara.getQuantiteRecue() != null 
                        ? lignePrepara.getQuantiteRecue() 
                        : detail.getQuantite();
                    
                    // Récupérer ou créer le produit
                    Produit produit = produitService.findOrCreateFromArticle(detail.getArticle());
                    
                    if (produit != null && quantitePourStock != null && quantitePourStock > 0) {
                        // === CRÉATION AUTOMATIQUE DU LOT ===
                        String numeroLot = genererNumeroLot(produit, reception);
                        Lot lot = Lot.builder()
                                .codeLot(numeroLot)
                                .numeroLotFournisseur(numeroLot)
                                .produit(produit)
                                .dateReception(LocalDate.now())
                                .dateFabrication(lignePrepara.getDateFabrication())
                                .dateDlc(lignePrepara.getDateDlc())
                                .dateDluo(lignePrepara.getDateDluo())
                                .estBloque(false)
                                .utilisateur(utilisateur)
                                .dateCreation(LocalDateTime.now())
                                .build();
                        lot = lotRepository.save(lot);
                        lotsGeneres.add(lot);
                        
                        // === CRÉATION AUTOMATIQUE DU STOCK (avec quantité reçue) ===
                        Emplacement emplacement = null;
                        if (lignePrepara.getEmplacementId() != null) {
                            emplacement = emplacementService.findById(lignePrepara.getEmplacementId()).orElse(null);
                        }
                        
                        Stock stock = Stock.builder()
                                .produit(produit)
                                .lot(lot)
                                .codeLot(numeroLot)
                                .quantite(quantitePourStock)  // Utilise quantité reçue
                                .quantiteReservee(0)
                                .prixUnitaire(produit.getPrix())
                                .statut("DISPONIBLE")
                                .dateDlc(lignePrepara.getDateDlc())
                                .dateDluo(lignePrepara.getDateDluo())
                                .emplacement(emplacement)
                                .dateCreation(LocalDateTime.now())
                                .build();
                        stock = stockRepository.save(stock);
                        stocksGeneres.add(stock);
                        
                        // === CRÉER L'ENREGISTREMENT EMPLACEMENT_STOCK ===
                        if (emplacement != null) {
                            creerEmplacementStock(stock, emplacement, utilisateur);
                        }
                        
                        log.info("Lot {} et Stock {} créés pour produit {} (qte: {}, DLC: {}, DLUO: {})", 
                                 numeroLot, stock.getId(), produit.getLibelle(), detail.getQuantite(),
                                 lignePrepara.getDateDlc(), lignePrepara.getDateDluo());
                    }
                }
            }
        }

        reception.setStatut("Préparé");
        bonReceptionRepository.save(reception);

        log.info("Bon de réception préparé: {} lots et {} stocks générés", 
                 lotsGeneres.size(), stocksGeneres.size());

        // Notification temps réel
        for (Stock stock : stocksGeneres) {
            stockNotificationService.notifyStockUpdate(stock, "Réception marchandise - Lots et stocks générés");
        }

        return reception;
    }
    
    /**
     * Crée un bon de réception avec génération automatique des lots et stocks
     * Utilise le workflow complet: crée le bon + génère les lots/stocks en une seule opération
     */
    public BonReception creerBonReception(BonReceptionCreateDto dto, Long utilisateurId) {
        log.info("Création bon de réception pour commande {} par utilisateur {}", 
                 dto.getBonCommandeId(), utilisateurId);

        // Récupérer la commande
        BonCommande bonCommande = bonCommandeService.findById(dto.getBonCommandeId())
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        // Récupérer l'utilisateur
        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Créer le bon de réception en statut "Préparé" (génération directement activée)
        BonReception bonReception = BonReception.builder()
                .bonCommande(bonCommande)
                .utilisateur(utilisateur)
                .dateCreation(LocalDate.now())
                .statut("Préparé")
                .details(new ArrayList<>())
                .build();

        bonReception = bonReceptionRepository.save(bonReception);

        // Traiter chaque ligne de réception
        List<Lot> lotsGeneres = new ArrayList<>();
        List<Stock> stocksGeneres = new ArrayList<>();

        for (LigneReceptionDto ligne : dto.getLignes()) {
            // Récupérer le produit (via article ou directement)
            Produit produit = getProduitForLigne(ligne);
            
            if (produit != null) {
                // === CRÉATION AUTOMATIQUE DU LOT ===
                Lot lot = creerLotAutomatique(produit, ligne, bonReception, utilisateur);
                lotsGeneres.add(lot);
                
                // === CRÉATION AUTOMATIQUE DU STOCK ===
                Stock stock = creerStockAutomatique(produit, lot, ligne, utilisateur);
                stocksGeneres.add(stock);
                
                log.info("Lot {} et Stock {} créés pour produit {} (qte: {})", 
                         lot.getNumeroLotFournisseur(), stock.getCodeLot(), 
                         produit.getLibelle(), ligne.getQuantiteRecue());
            }
        }

        // Mettre à jour le statut de la commande si nécessaire
        bonCommandeService.updateStatut(bonCommande.getId(), 3, utilisateur); // 3 = Reçue

        log.info("Bon de réception créé: {} lots et {} stocks générés", 
                 lotsGeneres.size(), stocksGeneres.size());

        // Notification temps réel
        for (Stock stock : stocksGeneres) {
            stockNotificationService.notifyStockUpdate(stock, "Réception marchandise");
        }

        return bonReception;
    }

    /**
     * Crée un lot automatiquement à la réception
     */
    private Lot creerLotAutomatique(Produit produit, LigneReceptionDto ligne, 
                                     BonReception bonReception, Utilisateur utilisateur) {

        // Générer le numéro de lot si non fourni
        String numeroLot = ligne.getNumeroLot();
        if (numeroLot == null || numeroLot.isEmpty()) {
            numeroLot = genererNumeroLot(produit, bonReception);
        }

        // Calculer les dates si non fournies (basé sur les paramètres du produit)
        LocalDate dateDlc = ligne.getDateDlc();
        LocalDate dateDluo = ligne.getDateDluo();
        
        // Si le produit a une gestion DLC et pas de date fournie, on peut définir une date par défaut
        // (par exemple, date de réception + durée de vie du produit si configurée)

        Lot lot = Lot.builder()
                .codeLot(numeroLot)
                .numeroLotFournisseur(numeroLot)
                .produit(produit)
                .dateReception(LocalDate.now())
                .dateFabrication(ligne.getDateFabrication())
                .dateDlc(dateDlc)
                .dateDluo(dateDluo)
                .estBloque(false)
                .utilisateur(utilisateur)
                .dateCreation(LocalDateTime.now())
                .build();

        lot = lotRepository.save(lot);
        
        log.info("Lot automatique créé: {} pour produit {}", numeroLot, produit.getLibelle());
        
        return lot;
    }

    /**
     * Crée un stock automatiquement à la réception
     */
    private Stock creerStockAutomatique(Produit produit, Lot lot, 
                                         LigneReceptionDto ligne, Utilisateur utilisateur) {
        // Récupérer l'emplacement de destination
        Emplacement emplacement = null;
        if (ligne.getEmplacementId() != null) {
            emplacement = emplacementService.findById(ligne.getEmplacementId()).orElse(null);
        }

        // Déterminer le prix unitaire
        BigDecimal prixUnitaire = ligne.getPrixUnitaire();
        if (prixUnitaire == null && produit.getPrix() != null) {
            prixUnitaire = produit.getPrix();
        }

        // Générer le code lot du stock
        String codeLot = lot.getNumeroLotFournisseur();

        Stock stock = Stock.builder()
                .produit(produit)
                .lot(lot)
                .codeLot(codeLot)
                .quantite(ligne.getQuantiteRecue())
                .quantiteReservee(0)
                .prixUnitaire(prixUnitaire)
                .statut("DISPONIBLE")
                .dateDlc(lot.getDateDlc())
                .dateDluo(lot.getDateDluo())
                .emplacement(emplacement)
                .dateCreation(LocalDateTime.now())
                .build();

        stock = stockRepository.save(stock);
        
        // === CRÉER L'ENREGISTREMENT EMPLACEMENT_STOCK ===
        if (emplacement != null) {
            creerEmplacementStock(stock, emplacement, utilisateur);
        }
        
        log.info("Stock automatique créé: {} (qte: {}) pour produit {}", 
                 codeLot, ligne.getQuantiteRecue(), produit.getLibelle());
        
        return stock;
    }



    /**
     * Récupère le produit associé à une ligne de réception
     */
    private Produit getProduitForLigne(LigneReceptionDto ligne) {
        // Si un produit est directement spécifié
        if (ligne.getProduitId() != null) {
            return produitService.findById(ligne.getProduitId()).orElse(null);
        }
        
        // Si un article est spécifié, on cherche le produit correspondant
        // (Note: cela dépend de votre modèle - Article et Produit peuvent être liés)
        if (ligne.getArticleId() != null) {
            // Ici, on suppose qu'il y a une correspondance Article -> Produit
            // À adapter selon votre modèle de données
            Article article = articleService.findById(ligne.getArticleId()).orElse(null);
            if (article != null) {
                // Chercher le produit avec le même libellé ou code
                return produitService.findByLibelle(article.getLibelle()).orElse(null);
            }
        }
        
        return null;
    }

    /**
     * Crée un enregistrement EmplacementStock pour associer un stock à un emplacement
     */
    private void creerEmplacementStock(Stock stock, Emplacement emplacement, Utilisateur utilisateur) {
        EmplacementStock emplacementStock = EmplacementStock.builder()
                .stock(stock)
                .emplacement(emplacement)
                .utilisateur(utilisateur)
                .dateCreation(LocalDate.now())
                .build();
        emplacementStockRepository.save(emplacementStock);
        log.info("EmplacementStock créé pour stock {} à l'emplacement {}", 
                 stock.getId(), emplacement.getLibelle());
    }

    /**
     * Génère une référence de mouvement d'entrée unique
     * Format: ENT-XXX (incrémente automatiquement)
     */
    private String genererRefMvtEntree() {
        // Récupérer tous les mouvements existants
        List<MvtStock> mouvementsExistants = mvtStockRepository.findAll();

        // Trouver le plus grand numéro pour les mouvements commençant par "ENT-"
        int maxNumero = 0;
        for (MvtStock mouvement : mouvementsExistants) {
            if (mouvement.getReference() != null && mouvement.getReference().startsWith("ENT-")) {
                try {
                    String numeroStr = mouvement.getReference().substring(4); // Après "ENT-"
                    int numero = Integer.parseInt(numeroStr);
                    if (numero > maxNumero) {
                        maxNumero = numero;
                    }
                } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                    // Ignorer les mouvements avec un format invalide
                    continue;
                }
            }
        }

        // Incrémenter le numéro
        int nouveauNumero = maxNumero + 1;

        // Formatter sur 3 chiffres
        return String.format("ENT-%03d", nouveauNumero);
    }

    /**
     * Génère un numéro de lot unique
     * Format: LOT-XXX (incrémente automatiquement)
     */
    private String genererNumeroLot(Produit produit, BonReception bonReception) {
        // Récupérer tous les lots existants
        List<Lot> lotsExistants = lotRepository.findAll();

        // Trouver le plus grand numéro pour les lots commençant par "LOT-"
        int maxNumero = 0;
        for (Lot lot : lotsExistants) {
            if (lot.getCodeLot() != null && lot.getCodeLot().startsWith("LOT-")) {
                try {
                    String numeroStr = lot.getCodeLot().substring(4); // Après "LOT-"
                    int numero = Integer.parseInt(numeroStr);
                    if (numero > maxNumero) {
                        maxNumero = numero;
                    }
                } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                    // Ignorer les lots avec un format invalide
                    continue;
                }
            }
        }

        // Incrémenter le numéro
        int nouveauNumero = maxNumero + 1;

        // Formatter sur 3 chiffres
        return String.format("LOT-%03d", nouveauNumero);
    }

    /**
     * Réception rapide: crée un lot et un stock pour un produit donné
     * Méthode simplifiée pour les réceptions unitaires
     */
    public Stock receptionRapide(Long produitId, Integer quantite, BigDecimal prixUnitaire,
                                  LocalDate dateDlc, LocalDate dateDluo, 
                                  Long emplacementId, Long utilisateurId) {
        Produit produit = produitService.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Créer le lot
        String numeroLot = genererNumeroLot(produit, null);
        Lot lot = Lot.builder()
                .codeLot(numeroLot)
                .numeroLotFournisseur(numeroLot)
                .produit(produit)
                .dateReception(LocalDate.now())
                .dateDlc(dateDlc)
                .dateDluo(dateDluo)
                .estBloque(false)
                .utilisateur(utilisateur)
                .dateCreation(LocalDateTime.now())
                .build();
        lot = lotRepository.save(lot);

        // Créer le stock
        Emplacement emplacement = null;
        if (emplacementId != null) {
            emplacement = emplacementService.findById(emplacementId).orElse(null);
        }

        BigDecimal prix = prixUnitaire != null ? prixUnitaire : produit.getPrix();

        Stock stock = Stock.builder()
                .produit(produit)
                .lot(lot)
                .codeLot(numeroLot)
                .quantite(quantite)
                .quantiteReservee(0)
                .prixUnitaire(prix)
                .statut("DISPONIBLE")
                .dateDlc(dateDlc)
                .dateDluo(dateDluo)
                .emplacement(emplacement)
                .dateCreation(LocalDateTime.now())
                .build();
        stock = stockRepository.save(stock);

        // === CRÉER L'ENREGISTREMENT EMPLACEMENT_STOCK ===
        if (emplacement != null) {
            creerEmplacementStock(stock, emplacement, utilisateur);
        }

        // Créer le mouvement d'entrée
        MouvementStockCreateDto dto = MouvementStockCreateDto.builder()
                .stockId(stock.getId())
                .quantite(quantite)
                .motif("Réception rapide")
                .emplacementDestinationId(emplacementId)
                .build();
        mouvementStockService.creerMouvementEntree(dto, utilisateurId);

        // Notification
        stockNotificationService.notifyStockUpdate(stock, "Réception rapide");

        log.info("Réception rapide: Lot {} et Stock {} créés pour {} ({} unités)", 
                 numeroLot, stock.getId(), produit.getLibelle(), quantite);

        return stock;
    }

    /**
     * Conversion en DTO
     */
    public BonReceptionDto toDto(BonReception br) {
        List<BonReceptionDetailDto> detailDtos = new ArrayList<>();
        BigDecimal valeurTotale = BigDecimal.ZERO;
        int totalQuantite = 0;

        if (br.getDetails() != null) {
            for (BonReceptionDetail detail : br.getDetails()) {
                BigDecimal montant = BigDecimal.ZERO;
                // Calcul du montant si applicable
                
                detailDtos.add(BonReceptionDetailDto.builder()
                        .id(detail.getId())
                        .articleId(detail.getArticle() != null ? detail.getArticle().getId() : null)
                        .articleLibelle(detail.getArticle() != null ? detail.getArticle().getLibelle() : null)
                        .quantite(detail.getQuantite())
                        .build());
                
                if (detail.getQuantite() != null) {
                    totalQuantite += detail.getQuantite();
                }
            }
        }

        return BonReceptionDto.builder()
                .id(br.getId())
                .dateCreation(br.getDateCreation())
                .statut(br.getStatut())
                .bonCommandeId(br.getBonCommande() != null ? br.getBonCommande().getId() : null)
                .utilisateurId(br.getUtilisateur() != null ? br.getUtilisateur().getId() : null)
                .utilisateurNom(br.getUtilisateur() != null ? br.getUtilisateur().getNom() : null)
                .details(detailDtos)
                .totalLignes(detailDtos.size())
                .totalQuantite(totalQuantite)
                .valeurTotale(valeurTotale)
                .build();
    }

    public List<BonReceptionDto> toDtoList(List<BonReception> bonReceptions) {
        return bonReceptions.stream().map(this::toDto).collect(Collectors.toList());
    }
}
