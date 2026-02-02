package com.gestion.service;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MouvementStockService {

    private final MvtStockRepository mvtStockRepository;
    private final MvtStockTypeRepository mvtStockTypeRepository;
    private final StockRepository stockRepository;
    private final EmplacementRepository emplacementRepository;
    private final UtilisateurService utilisateurService;
    private final ProduitService produitService;
    private final StockValuationService stockValuationService;
    @Lazy
    private final StockNotificationService stockNotificationService;

    public List<MvtStock> findAll() {
        return mvtStockRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<MvtStock> findById(Long id) {
        return mvtStockRepository.findById(id);
    }

    public List<MvtStock> findByStock(Long stockId) {
        return mvtStockRepository.findByStockId(stockId);
    }

    public List<MvtStock> findByProduit(Long produitId) {
        return mvtStockRepository.findByProduitId(produitId);
    }

    public List<MvtStock> findByLot(Long lotId) {
        return mvtStockRepository.findByLotId(lotId);
    }

    public List<MvtStock> findByUtilisateur(Long utilisateurId) {
        return mvtStockRepository.findByUtilisateurId(utilisateurId);
    }

    public List<MvtStock> findByDateBetween(LocalDate startDate, LocalDate endDate) {
        return mvtStockRepository.findByDateCreationBetween(startDate, endDate);
    }

    /**
     * Retourne les mouvements associés à une référence de document (ex: CMD-123)
     */
    public List<MvtStock> findByDocumentReference(String documentReference) {
        return mvtStockRepository.findByDocumentReference(documentReference);
    }

    public List<MvtStock> findByType(Long typeId) {
        return mvtStockRepository.findByMvtStockTypeId(typeId);
    }

    public List<MvtStock> findByEmplacement(Long emplacementId) {
        return mvtStockRepository.findByEmplacementId(emplacementId);
    }

    public List<MvtStock> findByDepot(Long depotId) {
        return mvtStockRepository.findByDepotId(depotId);
    }

    public List<MvtStock> searchMouvements(Long produitId, Long lotId, Long typeId, 
                                            Long utilisateurId, LocalDate startDate, LocalDate endDate) {
        // Gérer les différentes combinaisons de dates pour éviter l'erreur PostgreSQL
        if (startDate != null && endDate != null) {
            return mvtStockRepository.searchMouvementsAvecDates(produitId, lotId, typeId, utilisateurId, startDate, endDate);
        } else if (startDate != null) {
            return mvtStockRepository.searchMouvementsAvecDateDebut(produitId, lotId, typeId, utilisateurId, startDate);
        } else if (endDate != null) {
            return mvtStockRepository.searchMouvementsAvecDateFin(produitId, lotId, typeId, utilisateurId, endDate);
        } else {
            return mvtStockRepository.searchMouvementsSansDates(produitId, lotId, typeId, utilisateurId);
        }
    }

    public MvtStock save(MvtStock mvtStock) {
        return mvtStockRepository.save(mvtStock);
    }

    // Creer un mouvement d'entree
    public MvtStock creerMouvementEntree(MouvementStockCreateDto dto, Long utilisateurId) {
        MvtStockType typeEntree = mvtStockTypeRepository.findByLibelle("Entree")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Entree");
                    return mvtStockTypeRepository.save(type);
                });

        Stock stock = getOrCreateStock(dto);
        stock.setQuantite((stock.getQuantite() != null ? stock.getQuantite() : 0) + dto.getQuantite());
        stockRepository.save(stock);

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        Emplacement emplacement = null;
        if (dto.getEmplacementDestinationId() != null) {
            emplacement = emplacementRepository.findById(dto.getEmplacementDestinationId()).orElse(null);
            stock.setEmplacement(emplacement);
            stockRepository.save(stock);
        }

        MvtStock mvtStock = MvtStock.builder()
                .reference(genererReference("ENT"))
                .quantite(dto.getQuantite())
                .mvtStockType(typeEntree)
                .stock(stock)
                .utilisateur(utilisateur)
                .emplacementDestination(emplacement)
                .motif(dto.getMotif())
                .documentReference(dto.getDocumentReference())
                .dateCreation(LocalDate.now())
                .dateHeureCreation(LocalDateTime.now())
                .build();

        MvtStock saved = mvtStockRepository.save(mvtStock);
        
        // Notification temps réel
        stockNotificationService.notifyMouvement(saved);
        checkAndNotifyStockAlerts(stock);
        
        return saved;
    }

    // Creer un mouvement de sortie sur un stock specifique
    public MvtStock creerMouvementSortie(Long stockId, Integer quantite, String motif, 
                                          String documentReference, Long utilisateurId) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));

        if (stock.getQuantiteDisponible() < quantite) {
            throw new RuntimeException("Quantite insuffisante. Disponible: " + stock.getQuantiteDisponible());
        }

        MvtStockType typeSortie = mvtStockTypeRepository.findByLibelle("Sortie")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Sortie");
                    return mvtStockTypeRepository.save(type);
                });

        // Calculer le prix de sortie selon la methode du produit
        BigDecimal prixSortie = stockValuationService.calculerPrixSortie(stock.getProduit(), stock);

        stock.setQuantite(stock.getQuantite() - quantite);
        stockRepository.save(stock);

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        MvtStock mvtStock = MvtStock.builder()
                .reference(genererReference("SOR"))
                .quantite(quantite)
                .mvtStockType(typeSortie)
                .stock(stock)
                .utilisateur(utilisateur)
                .emplacementSource(stock.getEmplacement())
                .motif(motif)
                .documentReference(documentReference)
                .prixUnitaire(prixSortie)
                .valeurMouvement(prixSortie.multiply(BigDecimal.valueOf(quantite)))
                .dateCreation(LocalDate.now())
                .dateHeureCreation(LocalDateTime.now())
                .build();

        MvtStock saved = mvtStockRepository.save(mvtStock);
        
        // Notification temps réel
        stockNotificationService.notifyMouvement(saved);
        checkAndNotifyStockAlerts(stock);
        
        return saved;
    }

    /**
     * NOUVELLE METHODE: Sortie automatique selon FIFO/FEFO/LIFO
     * Selectionne automatiquement les lots selon la methode configuree sur le produit
     * @param typeValeurSortie Type de valorisation: CMUP ou COUT_REEL
     */
    public List<MvtStock> creerMouvementSortieAuto(Long produitId, Integer quantiteDemandee, 
                                                    String motif, String documentReference, 
                                                    Long utilisateurId, TypeValeurSortie typeValeurSortie) {
        Produit produit = produitService.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouve"));

        // Valorisation par defaut: cout reel
        if (typeValeurSortie == null) {
            typeValeurSortie = TypeValeurSortie.COUT_REEL;
        }

        // Verifier la disponibilite totale (tenir compte des quantites reservees)
        if (!stockValuationService.verifierDisponibilite(produitId, quantiteDemandee)) {
            int disponible = stockValuationService.getTotalQuantiteDisponible(produitId);
            throw new RuntimeException("Quantite insuffisante. Demande: " + quantiteDemandee
                + ", Disponible (disponible - reservee): " + disponible);
        }

        // Selectionner les stocks selon la methode (FIFO, FEFO, LIFO)
        List<Stock> stocksOrdonnes = stockValuationService.selectionnerStocksPourSortie(produit, quantiteDemandee);
        
        log.info("Sortie automatique {} - Produit: {}, Quantite: {}, Methode: {}, Valorisation: {}", 
                 produit.getMethodeSortie(), produit.getLibelle(), quantiteDemandee, 
                 produit.getMethodeSortie(), typeValeurSortie);

        List<MvtStock> mouvements = new ArrayList<>();
        int quantiteRestante = quantiteDemandee;

        MvtStockType typeSortie = mvtStockTypeRepository.findByLibelle("Sortie")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Sortie");
                    return mvtStockTypeRepository.save(type);
                });

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        // Calculer le CMUP une seule fois si necessaire
        BigDecimal cmup = null;
        if (typeValeurSortie == TypeValeurSortie.CMUP) {
            cmup = stockValuationService.calculerCMUP(produitId);
            log.info("  -> CMUP calcule: {} Ar", cmup);
        }

        // Parcourir les stocks dans l'ordre de la methode choisie
        for (Stock stock : stocksOrdonnes) {
            if (quantiteRestante <= 0) break;

            int disponible = stock.getQuantiteDisponible();
            if (disponible <= 0) continue;

            int quantiteASortir = Math.min(disponible, quantiteRestante);
            
            // Calculer le prix selon le type de valorisation choisi
            BigDecimal prixSortie;
            if (typeValeurSortie == TypeValeurSortie.CMUP) {
                prixSortie = cmup;
            } else {
                // Cout reel: prix unitaire du lot
                prixSortie = stock.getPrixUnitaire() != null ? stock.getPrixUnitaire() : BigDecimal.ZERO;
            }

            // Deduire du stock
            stock.setQuantite(stock.getQuantite() - quantiteASortir);
            stockRepository.save(stock);

            // Creer le mouvement avec la methode de sortie et le type de valorisation
            final TypeValeurSortie finalTypeValeur = typeValeurSortie;
            MvtStock mvtStock = MvtStock.builder()
                    .reference(genererReference("SOR"))
                    .quantite(quantiteASortir)
                    .mvtStockType(typeSortie)
                    .stock(stock)
                    .utilisateur(utilisateur)
                    .emplacementSource(stock.getEmplacement())
                    .motif(motif + " [" + produit.getMethodeSortie() + " - " + typeValeurSortie + "]")
                    .documentReference(documentReference)
                    .methodeSortie(produit.getMethodeSortie())
                    .typeValeurSortie(finalTypeValeur)
                    .prixUnitaire(prixSortie)
                    .valeurMouvement(prixSortie.multiply(BigDecimal.valueOf(quantiteASortir)))
                    .dateCreation(LocalDate.now())
                    .dateHeureCreation(LocalDateTime.now())
                    .build();

            mouvements.add(mvtStockRepository.save(mvtStock));
            quantiteRestante -= quantiteASortir;

            log.info("  -> Sortie lot {}: {} unites a {} Ar ({}) (reste: {})", 
                     stock.getCodeLot(), quantiteASortir, prixSortie, typeValeurSortie, quantiteRestante);
        }

        if (quantiteRestante > 0) {
            throw new RuntimeException("Erreur: impossible de satisfaire la demande. Reste: " + quantiteRestante);
        }

        // Notifications
        for (MvtStock mvt : mouvements) {
            stockNotificationService.notifyMouvement(mvt);
            checkAndNotifyStockAlerts(mvt.getStock());
        }

        return mouvements;
    }

    /**
     * Sortie automatique avec methode par defaut (COUT_REEL)
     */
    public List<MvtStock> creerMouvementSortieAuto(Long produitId, Integer quantiteDemandee, 
                                                    String motif, String documentReference, 
                                                    Long utilisateurId) {
        return creerMouvementSortieAuto(produitId, quantiteDemandee, motif, documentReference, 
                                        utilisateurId, TypeValeurSortie.COUT_REEL);
    }

    /**
     * Sortie avec methode specifique (override de la methode du produit)
     */
    public List<MvtStock> creerMouvementSortieAvecMethode(Long produitId, Integer quantiteDemandee,
                                                          MethodeSortie methode, 
                                                          TypeValeurSortie typeValeurSortie,
                                                          String motif,
                                                          String documentReference, Long utilisateurId) {
        Produit produit = produitService.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouve"));

        // Sauvegarder temporairement la methode originale
        MethodeSortie methodeOriginale = produit.getMethodeSortie();
        
        try {
            // Appliquer la methode specifique temporairement
            produit.setMethodeSortie(methode);
            return creerMouvementSortieAuto(produitId, quantiteDemandee, motif, documentReference, 
                                            utilisateurId, typeValeurSortie);
        } finally {
            // Restaurer la methode originale
            produit.setMethodeSortie(methodeOriginale);
        }
    }

    // Creer un mouvement d'ajustement
    public MvtStock creerMouvementAjustement(Long stockId, Integer nouvelleQuantite, String motif, Long utilisateurId) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));

        MvtStockType typeAjustement = mvtStockTypeRepository.findByLibelle("Ajustement")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Ajustement");
                    return mvtStockTypeRepository.save(type);
                });

        int difference = nouvelleQuantite - (stock.getQuantite() != null ? stock.getQuantite() : 0);
        stock.setQuantite(nouvelleQuantite);
        stockRepository.save(stock);

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        MvtStock mvtStock = MvtStock.builder()
                .reference(genererReference("AJU"))
                .quantite(difference)
                .mvtStockType(typeAjustement)
                .stock(stock)
                .utilisateur(utilisateur)
                .motif(motif)
                .dateCreation(LocalDate.now())
                .dateHeureCreation(LocalDateTime.now())
                .build();

        MvtStock saved = mvtStockRepository.save(mvtStock);
        
        // Notification temps réel
        stockNotificationService.notifyMouvement(saved);
        checkAndNotifyStockAlerts(stock);
        
        return saved;
    }

    /**
     * Vérifie et envoie les alertes de stock si nécessaire
     */
    private void checkAndNotifyStockAlerts(Stock stock) {
        if (stock.getProduit() != null && stock.getQuantite() != null) {
            Produit produit = stock.getProduit();
            int qte = stock.getQuantite();
            
            if (produit.getSeuilCritique() != null && qte <= produit.getSeuilCritique()) {
                stockNotificationService.notifyStockAlerte(stock, true);
            } else if (produit.getSeuilAlerte() != null && qte <= produit.getSeuilAlerte()) {
                stockNotificationService.notifyStockAlerte(stock, false);
            }
        }
    }

    private Stock getOrCreateStock(MouvementStockCreateDto dto) {
        if (dto.getStockId() != null) {
            return stockRepository.findById(dto.getStockId())
                    .orElseThrow(() -> new RuntimeException("Stock non trouve"));
        }

        // Creer un nouveau stock
        Produit produit = produitService.findById(dto.getProduitId())
                .orElseThrow(() -> new RuntimeException("Produit non trouve"));

        Stock stock = Stock.builder()
                .produit(produit)
                .codeLot(dto.getCodeLot())
                .dateDlc(dto.getDateDlc())
                .dateDluo(dto.getDateDluo())
                .quantite(0)
                .quantiteReservee(0)
                .statut("DISPONIBLE")
                .prixUnitaire(produit.getPrix())
                .build();

        return stockRepository.save(stock);
    }

    public String genererReference(String prefix) {
        return prefix + "-" + LocalDate.now().toString().replace("-", "") + "-" + 
               UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    // Statistiques
    public long countMouvementsJour() {
        return mvtStockRepository.countByDate(LocalDate.now());
    }

    public long countMouvementsSemaine() {
        LocalDate startOfWeek = LocalDate.now().minusDays(7);
        return mvtStockRepository.countByDateBetween(startOfWeek, LocalDate.now());
    }

    public long countMouvementsMois() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        return mvtStockRepository.countByDateBetween(startOfMonth, LocalDate.now());
    }

    public List<Object[]> countByType() {
        return mvtStockRepository.countByType();
    }

    /**
     * Recupere les mouvements les plus recents
     */
    public List<MvtStock> findRecentMouvements(int limit) {
        List<MvtStock> all = mvtStockRepository.findAllByOrderByDateCreationDesc();
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    // Types de mouvement
    public List<MvtStockType> findAllTypes() {
        return mvtStockTypeRepository.findAll();
    }

    public MvtStockType getOrCreateType(String libelle) {
        return mvtStockTypeRepository.findByLibelle(libelle)
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle(libelle);
                    return mvtStockTypeRepository.save(type);
                });
    }

    /**
     * Créer un mouvement de réservation (ne décrémente pas la quantité, juste marque comme réservé)
     */
    @Transactional
    public MvtStock creerMouvementReservation(Long stockId, Integer quantite, String motif, 
                                               String documentReference, Long utilisateurId) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));

        if (stock.getQuantiteDisponible() < quantite) {
            throw new RuntimeException("Quantite disponible insuffisante. Disponible: " + stock.getQuantiteDisponible());
        }

        MvtStockType typeReservation = mvtStockTypeRepository.findByLibelle("Reservation")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Reservation");
                    return mvtStockTypeRepository.save(type);
                });

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        MvtStock mvtStock = MvtStock.builder()
                .reference(genererReference("RES"))
                .quantite(quantite)
                .mvtStockType(typeReservation)
                .stock(stock)
                .utilisateur(utilisateur)
                .emplacementSource(stock.getEmplacement())
                .motif(motif)
                .documentReference(documentReference)
                .dateCreation(LocalDate.now())
                .dateHeureCreation(LocalDateTime.now())
                .build();

        return mvtStockRepository.save(mvtStock);
    }

    /**
     * Créer une sortie de stock depuis une réservation (décrémente la quantité et la quantité réservée)
     */
    @Transactional
    public MvtStock creerMouvementSortieDepuisReservation(Long stockId, Integer quantite, String motif, 
                                                           String documentReference, Long utilisateurId) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));

        if (stock.getQuantite() < quantite) {
            throw new RuntimeException("Quantite insuffisante dans le stock. Disponible: " + stock.getQuantite());
        }

        MvtStockType typeSortie = mvtStockTypeRepository.findByLibelle("Sortie")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Sortie");
                    return mvtStockTypeRepository.save(type);
                });

        // Calculer le prix de sortie
        BigDecimal prixSortie = stockValuationService.calculerPrixSortie(stock.getProduit(), stock);

        // Décrémenter la quantité du stock
        stock.setQuantite(stock.getQuantite() - quantite);
        
        // Décrémenter la quantité réservée
        int nouvelleQuantiteReservee = (stock.getQuantiteReservee() != null ? stock.getQuantiteReservee() : 0) - quantite;
        stock.setQuantiteReservee(Math.max(0, nouvelleQuantiteReservee));
        
        stockRepository.save(stock);

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        MvtStock mvtStock = MvtStock.builder()
                .reference(genererReference("SOR"))
                .quantite(quantite)
                .mvtStockType(typeSortie)
                .stock(stock)
                .utilisateur(utilisateur)
                .emplacementSource(stock.getEmplacement())
                .motif(motif)
                .documentReference(documentReference)
                .prixUnitaire(prixSortie)
                .valeurMouvement(prixSortie.multiply(BigDecimal.valueOf(quantite)))
                .dateCreation(LocalDate.now())
                .dateHeureCreation(LocalDateTime.now())
                .build();

        MvtStock saved = mvtStockRepository.save(mvtStock);
        
        // Notifications
        stockNotificationService.notifyMouvement(saved);
        checkAndNotifyStockAlerts(stock);
        
        return saved;
    }

    // Conversion DTO
    public MvtStockDto toDto(MvtStock mvt) {
        return MvtStockDto.builder()
                .id(mvt.getId())
                .reference(mvt.getReference())
                .quantite(mvt.getQuantite())
                .dateCreation(mvt.getDateCreation())
                .dateHeureCreation(mvt.getDateHeureCreation())
                .motif(mvt.getMotif())
                .documentReference(mvt.getDocumentReference())
                .mvtStockTypeId(mvt.getMvtStockType() != null ? mvt.getMvtStockType().getId() : null)
                .typeLibelle(mvt.getMvtStockType() != null ? mvt.getMvtStockType().getLibelle() : null)
                .stockId(mvt.getStock() != null ? mvt.getStock().getId() : null)
                .stockCodeLot(mvt.getStock() != null ? mvt.getStock().getCodeLot() : null)
                .produitLibelle(mvt.getStock() != null && mvt.getStock().getProduit() != null ? 
                        mvt.getStock().getProduit().getLibelle() : null)
                .utilisateurId(mvt.getUtilisateur() != null ? mvt.getUtilisateur().getId() : null)
                .utilisateurNom(mvt.getUtilisateur() != null ? mvt.getUtilisateur().getNom() : null)
                .emplacementSourceId(mvt.getEmplacementSource() != null ? mvt.getEmplacementSource().getId() : null)
                .emplacementSourceCode(mvt.getEmplacementSource() != null ? mvt.getEmplacementSource().getCode() : null)
                .emplacementDestinationId(mvt.getEmplacementDestination() != null ? mvt.getEmplacementDestination().getId() : null)
                .emplacementDestinationCode(mvt.getEmplacementDestination() != null ? mvt.getEmplacementDestination().getCode() : null)
                .build();
    }

    public List<MvtStockDto> toDtoList(List<MvtStock> mouvements) {
        return mouvements.stream().map(this::toDto).collect(Collectors.toList());
    }
}
