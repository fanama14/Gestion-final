package com.gestion.service;

import com.gestion.dto.ValorisationGlobaleDto;
import com.gestion.dto.ValorisationStockDto;
import com.gestion.entity.*;
import com.gestion.repository.MvtStockRepository;
import com.gestion.repository.ProduitRepository;
import com.gestion.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service de valorisation du stock
 * Gere le calcul du CMUP (Cout Moyen Unitaire Pondere)
 * et les methodes de sortie FIFO, FEFO, LIFO
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class StockValuationService {

    private final StockRepository stockRepository;
    private final MvtStockRepository mvtStockRepository;
    private final ProduitRepository produitRepository;

    // ========================================================================
    // CMUP - Cout Moyen Unitaire Pondere
    // ========================================================================

    /**
     * Calcule le CMUP pour un produit donne
     * CMUP = (Valeur totale du stock) / (Quantite totale en stock)
     */
    public BigDecimal calculerCMUP(Long produitId) {
        List<Stock> stocks = stockRepository.findByProduitId(produitId);
        
        if (stocks.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal valeurTotale = BigDecimal.ZERO;
        int quantiteTotale = 0;

        for (Stock stock : stocks) {
            if (stock.getQuantite() != null && stock.getQuantite() > 0 
                && stock.getPrixUnitaire() != null) {
                valeurTotale = valeurTotale.add(
                    stock.getPrixUnitaire().multiply(BigDecimal.valueOf(stock.getQuantite()))
                );
                quantiteTotale += stock.getQuantite();
            }
        }

        if (quantiteTotale == 0) {
            return BigDecimal.ZERO;
        }

        return valeurTotale.divide(BigDecimal.valueOf(quantiteTotale), 4, RoundingMode.HALF_UP);
    }

    /**
     * Met a jour le CMUP apres une entree de stock
     * Nouveau CMUP = (Ancienne valeur + Nouvelle valeur) / (Ancienne qte + Nouvelle qte)
     */
    public BigDecimal calculerNouveauCMUP(Long produitId, Integer nouvelleQuantite, BigDecimal nouveauPrixUnitaire) {
        BigDecimal cmupActuel = calculerCMUP(produitId);
        Integer quantiteActuelle = getTotalQuantite(produitId);

        if (quantiteActuelle == 0) {
            return nouveauPrixUnitaire;
        }

        BigDecimal valeurActuelle = cmupActuel.multiply(BigDecimal.valueOf(quantiteActuelle));
        BigDecimal nouvelleValeur = nouveauPrixUnitaire.multiply(BigDecimal.valueOf(nouvelleQuantite));
        int nouvelleQuantiteTotale = quantiteActuelle + nouvelleQuantite;

        if (nouvelleQuantiteTotale == 0) {
            return BigDecimal.ZERO;
        }

        return valeurActuelle.add(nouvelleValeur)
                .divide(BigDecimal.valueOf(nouvelleQuantiteTotale), 4, RoundingMode.HALF_UP);
    }

    /**
     * Calcule la valeur totale du stock pour un produit
     */
    public BigDecimal calculerValeurTotaleStock(Long produitId) {
        BigDecimal cmup = calculerCMUP(produitId);
        Integer quantite = getTotalQuantite(produitId);
        return cmup.multiply(BigDecimal.valueOf(quantite));
    }

    /**
     * Obtient la quantite totale en stock pour un produit
     */
    public Integer getTotalQuantite(Long produitId) {
        Integer total = stockRepository.getTotalQuantityByProduit(produitId);
        return total != null ? total : 0;
    }

    /**
     * Obtient la quantite totale disponible (quantite - reservee) pour un produit
     */
    public Integer getTotalQuantiteDisponible(Long produitId) {
        List<Stock> stocks = stockRepository.findByProduitFifo(produitId);
        int quantiteDisponible = stocks.stream()
                .mapToInt(Stock::getQuantiteDisponible)
                .sum();
        return quantiteDisponible;
    }

    // ========================================================================
    // Selection automatique des stocks selon la methode de sortie
    // ========================================================================

    /**
     * Selectionne les stocks a utiliser pour une sortie selon la methode du produit
     * Note: CMUP n'est plus une methode de selection physique, 
     * c'est maintenant une methode de VALORISATION
     */
    public List<Stock> selectionnerStocksPourSortie(Produit produit, int quantiteDemandee) {
        MethodeSortie methode = produit.getMethodeSortie();
        if (methode == null) {
            methode = MethodeSortie.FIFO; // Par defaut
        }

        log.info("Selection des stocks pour sortie - Produit: {}, Methode: {}, Quantite: {}", 
                 produit.getLibelle(), methode, quantiteDemandee);

        return switch (methode) {
            case FIFO -> stockRepository.findByProduitFifo(produit.getId());
            case FEFO -> stockRepository.findByProduitFefo(produit.getId());
            case LIFO -> stockRepository.findByProduitLifo(produit.getId());
        };
    }

    /**
     * Verifie si la quantite demandee est disponible
     */
    public boolean verifierDisponibilite(Long produitId, int quantiteDemandee) {
        List<Stock> stocks = stockRepository.findByProduitFifo(produitId);
        int quantiteDisponible = stocks.stream()
                .mapToInt(Stock::getQuantiteDisponible)
                .sum();
        return quantiteDisponible >= quantiteDemandee;
    }

    /**
     * Calcule le prix de sortie selon le type de valorisation choisi
     * @param typeValeur Type de valorisation (CMUP ou COUT_REEL)
     * @param produit Le produit concerné
     * @param stock Le lot concerné
     * @return Le prix unitaire de sortie
     */
    public BigDecimal calculerPrixSortie(TypeValeurSortie typeValeur, Produit produit, Stock stock) {
        if (typeValeur == TypeValeurSortie.CMUP) {
            return calculerCMUP(produit.getId());
        }
        // COUT_REEL: prix unitaire du lot
        return stock.getPrixUnitaire() != null ? stock.getPrixUnitaire() : BigDecimal.ZERO;
    }

    /**
     * @deprecated Utiliser calculerPrixSortie(TypeValeurSortie, Produit, Stock) a la place
     */
    @Deprecated
    public BigDecimal calculerPrixSortie(Produit produit, Stock stock) {
        // Par défaut, retourne le cout reel (ancien comportement)
        return stock.getPrixUnitaire() != null ? stock.getPrixUnitaire() : BigDecimal.ZERO;
    }

    /**
     * Obtient les statistiques de valorisation pour un produit
     */
    public StockValuationStats getValuationStats(Long produitId) {
        BigDecimal cmup = calculerCMUP(produitId);
        Integer quantite = getTotalQuantite(produitId);
        BigDecimal valeurTotale = calculerValeurTotaleStock(produitId);
        
        List<Stock> stocks = stockRepository.findByProduitId(produitId);
        int nbLots = (int) stocks.stream().filter(s -> s.getQuantite() > 0).count();
        
        BigDecimal prixMin = stocks.stream()
                .filter(s -> s.getPrixUnitaire() != null && s.getQuantite() > 0)
                .map(Stock::getPrixUnitaire)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal prixMax = stocks.stream()
                .filter(s -> s.getPrixUnitaire() != null && s.getQuantite() > 0)
                .map(Stock::getPrixUnitaire)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        return new StockValuationStats(cmup, quantite, valeurTotale, nbLots, prixMin, prixMax);
    }

    /**
     * Classe interne pour les statistiques de valorisation
     */
    public record StockValuationStats(
            BigDecimal cmup,
            Integer quantiteTotale,
            BigDecimal valeurTotale,
            int nombreLots,
            BigDecimal prixMinimum,
            BigDecimal prixMaximum
    ) {}

    // ========================================================================
    // Valorisation globale du stock avec détails
    // ========================================================================

    /**
     * Obtient la valorisation globale de tout le stock avec les détails ligne par ligne
     * @param typeValorisation "COUT_REEL" ou "CMUP"
     * @param produitId Filtre optionnel par produit
     * @param siteId Filtre optionnel par site
     * @param depotId Filtre optionnel par dépôt
     * @param emplacementId Filtre optionnel par emplacement
     * @param methodeSortie Filtre optionnel par méthode de sortie (FIFO, LIFO, FEFO)
     */
    public ValorisationGlobaleDto getValorisationGlobale(String typeValorisation, Long produitId, Long siteId, Long depotId, Long emplacementId, String methodeSortie) {
        List<Stock> stocks = stockRepository.findAllWithPositiveQuantity();
        
        // Appliquer les filtres
        if (produitId != null) {
            stocks = stocks.stream()
                    .filter(s -> s.getProduit() != null && produitId.equals(s.getProduit().getId()))
                    .collect(Collectors.toList());
        }
        if (siteId != null) {
            stocks = stocks.stream()
                    .filter(s -> s.getEmplacement() != null && 
                                s.getEmplacement().getDepot() != null && 
                                s.getEmplacement().getDepot().getSite() != null &&
                                siteId.equals(s.getEmplacement().getDepot().getSite().getId()))
                    .collect(Collectors.toList());
        }
        if (depotId != null) {
            stocks = stocks.stream()
                    .filter(s -> s.getEmplacement() != null && 
                                s.getEmplacement().getDepot() != null && 
                                depotId.equals(s.getEmplacement().getDepot().getId()))
                    .collect(Collectors.toList());
        }
        if (emplacementId != null) {
            stocks = stocks.stream()
                    .filter(s -> s.getEmplacement() != null && 
                                emplacementId.equals(s.getEmplacement().getId()))
                    .collect(Collectors.toList());
        }
        if (methodeSortie != null && !methodeSortie.isEmpty()) {
            stocks = stocks.stream()
                    .filter(s -> s.getProduit() != null && 
                                s.getProduit().getMethodeSortie() != null &&
                                methodeSortie.equals(s.getProduit().getMethodeSortie().name()))
                    .collect(Collectors.toList());
        }

        // Calculer le CMUP par produit (cache)
        Map<Long, BigDecimal> cmupParProduit = new HashMap<>();
        for (Stock stock : stocks) {
            if (stock.getProduit() != null && !cmupParProduit.containsKey(stock.getProduit().getId())) {
                cmupParProduit.put(stock.getProduit().getId(), calculerCMUP(stock.getProduit().getId()));
            }
        }

        // Calculer l'ordre de sortie pour chaque produit selon sa méthode
        Map<Long, Map<Long, Integer>> ordreParProduit = calculerOrdresSortie(stocks);

        // Convertir en DTOs
        List<ValorisationStockDto> details = new ArrayList<>();
        for (Stock stock : stocks) {
            ValorisationStockDto dto = convertToValorisationDto(stock, cmupParProduit, ordreParProduit);
            details.add(dto);
        }

        // Trier par produit puis par ordre de sortie
        details.sort(Comparator
                .comparing(ValorisationStockDto::getProduitLibelle, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ValorisationStockDto::getOrdreSortie, Comparator.nullsLast(Comparator.naturalOrder())));

        // Calculer les totaux
        BigDecimal valeurTotaleCoutReel = details.stream()
                .map(d -> d.getValeurCoutReel() != null ? d.getValeurCoutReel() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valeurTotaleCmup = details.stream()
                .map(d -> d.getValeurCmup() != null ? d.getValeurCmup() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer quantiteTotale = details.stream()
                .mapToInt(d -> d.getQuantite() != null ? d.getQuantite() : 0)
                .sum();

        long totalProduits = details.stream()
                .map(ValorisationStockDto::getProduitId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        long totalLots = details.stream()
                .map(ValorisationStockDto::getLotId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        // Statistiques par méthode
        long produitsMethodeFifo = countProduitsParMethode(details, "FIFO");
        long produitsMethodeLifo = countProduitsParMethode(details, "LIFO");
        long produitsMethodeFefo = countProduitsParMethode(details, "FEFO");

        return ValorisationGlobaleDto.builder()
                .totalLignesStock((long) details.size())
                .totalProduits(totalProduits)
                .totalLots(totalLots)
                .quantiteTotale(quantiteTotale)
                .valeurTotaleCoutReel(valeurTotaleCoutReel)
                .valeurTotaleCmup(valeurTotaleCmup)
                .ecartValorisation(valeurTotaleCmup.subtract(valeurTotaleCoutReel))
                .produitsMethodeFifo(produitsMethodeFifo)
                .produitsMethodeLifo(produitsMethodeLifo)
                .produitsMethodeFefo(produitsMethodeFefo)
                .details(details)
                .build();
    }

    /**
     * Calcule l'ordre de sortie pour chaque stock selon la méthode du produit
     */
    private Map<Long, Map<Long, Integer>> calculerOrdresSortie(List<Stock> stocks) {
        Map<Long, Map<Long, Integer>> result = new HashMap<>();
        
        // Grouper par produit
        Map<Long, List<Stock>> stocksParProduit = stocks.stream()
                .filter(s -> s.getProduit() != null)
                .collect(Collectors.groupingBy(s -> s.getProduit().getId()));

        for (Map.Entry<Long, List<Stock>> entry : stocksParProduit.entrySet()) {
            Long produitId = entry.getKey();
            List<Stock> stocksProduit = entry.getValue();
            
            if (stocksProduit.isEmpty()) continue;
            
            MethodeSortie methode = stocksProduit.get(0).getProduit().getMethodeSortie();
            if (methode == null) methode = MethodeSortie.FIFO;

            // Trier selon la méthode
            List<Stock> stocksTries = new ArrayList<>(stocksProduit);
            switch (methode) {
                case FIFO:
                    stocksTries.sort(Comparator.comparing(Stock::getDateCreation, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
                case LIFO:
                    stocksTries.sort(Comparator.comparing(Stock::getDateCreation, Comparator.nullsLast(Comparator.reverseOrder())));
                    break;
                case FEFO:
                    stocksTries.sort(Comparator.comparing(Stock::getDateDlc, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
            }

            // Attribuer les ordres
            Map<Long, Integer> ordres = new HashMap<>();
            int ordre = 1;
            for (Stock s : stocksTries) {
                ordres.put(s.getId(), ordre++);
            }
            result.put(produitId, ordres);
        }

        return result;
    }

    /**
     * Convertit un Stock en ValorisationStockDto
     */
    private ValorisationStockDto convertToValorisationDto(Stock stock, Map<Long, BigDecimal> cmupParProduit, 
                                                          Map<Long, Map<Long, Integer>> ordreParProduit) {
        BigDecimal prixReel = stock.getPrixUnitaire() != null ? stock.getPrixUnitaire() : BigDecimal.ZERO;
        BigDecimal cmup = stock.getProduit() != null ? 
                cmupParProduit.getOrDefault(stock.getProduit().getId(), BigDecimal.ZERO) : BigDecimal.ZERO;
        
        int quantite = stock.getQuantite() != null ? stock.getQuantite() : 0;
        
        BigDecimal valeurCoutReel = prixReel.multiply(BigDecimal.valueOf(quantite));
        BigDecimal valeurCmup = cmup.multiply(BigDecimal.valueOf(quantite));

        // Calculer si proche DLC
        boolean procheDlc = false;
        if (stock.getDateDlc() != null && stock.getProduit() != null) {
            int delai = stock.getProduit().getDelaiAlerteDlc() != null ? 
                    stock.getProduit().getDelaiAlerteDlc() : 30;
            procheDlc = stock.getDateDlc().minusDays(delai).isBefore(LocalDate.now()) && 
                        !stock.isExpire();
        }

        // Ordre de sortie
        Integer ordreSortie = null;
        if (stock.getProduit() != null && ordreParProduit.containsKey(stock.getProduit().getId())) {
            ordreSortie = ordreParProduit.get(stock.getProduit().getId()).get(stock.getId());
        }

        return ValorisationStockDto.builder()
                .stockId(stock.getId())
                .produitId(stock.getProduit() != null ? stock.getProduit().getId() : null)
                .lotId(stock.getLot() != null ? stock.getLot().getId() : null)
                .produitCode(stock.getProduit() != null ? stock.getProduit().getCode() : null)
                .produitLibelle(stock.getProduit() != null ? stock.getProduit().getLibelle() : null)
                .uniteLibelle(stock.getProduit() != null && stock.getProduit().getUnite() != null ? 
                        stock.getProduit().getUnite().getLibelle() : null)
                .methodeSortie(stock.getProduit() != null && stock.getProduit().getMethodeSortie() != null ?
                        stock.getProduit().getMethodeSortie().name() : "FIFO")
                .codeLot(stock.getCodeLot())
                .numeroLot(stock.getLot() != null ? stock.getLot().getCodeLot() : null)
                .dateDlc(stock.getDateDlc())
                .dateDluo(stock.getDateDluo())
                .emplacementId(stock.getEmplacement() != null ? stock.getEmplacement().getId() : null)
                .emplacementCode(stock.getEmplacement() != null ? stock.getEmplacement().getCode() : null)
                .depotId(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null ? 
                        stock.getEmplacement().getDepot().getId() : null)
                .depotNom(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null ? 
                        stock.getEmplacement().getDepot().getNom() : null)
                .quantite(quantite)
                .quantiteReservee(stock.getQuantiteReservee())
                .quantiteDisponible(stock.getQuantiteDisponible())
                .prixUnitaireReel(prixReel)
                .cmup(cmup)
                .valeurCoutReel(valeurCoutReel)
                .valeurCmup(valeurCmup)
                .statut(stock.getStatut())
                .expire(stock.isExpire())
                .procheDlc(procheDlc)
                .ordreSortie(ordreSortie)
                .build();
    }

    /**
     * Compte les produits distincts utilisant une méthode de sortie
     */
    private long countProduitsParMethode(List<ValorisationStockDto> details, String methode) {
        return details.stream()
                .filter(d -> methode.equals(d.getMethodeSortie()))
                .map(ValorisationStockDto::getProduitId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
    }
}
