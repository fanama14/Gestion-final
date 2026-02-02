package com.gestion.service;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StockService {

    private final StockRepository stockRepository;
    private final EmplacementStockRepository emplacementStockRepository;
    private final MvtStockRepository mvtStockRepository;
    private final ProduitRepository produitRepository;
    private final EmplacementRepository emplacementRepository;
    private final DepotRepository depotRepository;
    private final LotRepository lotRepository;
    private final StockValuationService stockValuationService;

    public List<Stock> findAll() {
        return stockRepository.findAll();
    }

    public List<Stock> findAllWithPositiveQuantity() {
        return stockRepository.findAllWithPositiveQuantity();
    }

    public Optional<Stock> findById(Long id) {
        return stockRepository.findById(id);
    }

    public List<Stock> findByProduit(Long produitId) {
        return stockRepository.findByProduitId(produitId);
    }

    public List<Stock> findByEmplacement(Long emplacementId) {
        return stockRepository.findByEmplacementId(emplacementId);
    }

    public List<Stock> findByDepot(Long depotId) {
        return stockRepository.findByDepotId(depotId);
    }

    public List<Stock> findByLot(Long lotId) {
        return stockRepository.findByLotId(lotId);
    }

    public List<Stock> findByStatut(String statut) {
        return stockRepository.findByStatut(statut);
    }

    public Integer getTotalQuantityByProduit(Long produitId) {
        Integer qty = stockRepository.getTotalQuantityByProduit(produitId);
        return qty != null ? qty : 0;
    }

    /**
     * Retourne la quantite totale disponible (quantite - reservee) pour un produit
     */
    public Integer getTotalAvailableQuantityByProduit(Long produitId) {
        return stockValuationService.getTotalQuantiteDisponible(produitId);
    }

    public Stock save(Stock stock) {
        if (stock.getId() == null && stock.getDateCreation() == null) {
            stock.setDateCreation(LocalDateTime.now());
        }
        return stockRepository.save(stock);
    }

    public void delete(Long id) {
        stockRepository.deleteById(id);
    }

    public long count() {
        return stockRepository.count();
    }

    // Filtrage multicritere
    public List<Stock> findWithFilters(StockFilterDto filter) {
        Specification<Stock> spec = Specification.where(null);

        if (filter.getProduitId() != null) {
            spec = spec.and((root, query, cb) -> 
                    cb.equal(root.get("produit").get("id"), filter.getProduitId()));
        }

        if (filter.getEmplacementId() != null) {
            spec = spec.and((root, query, cb) -> 
                    cb.equal(root.get("emplacement").get("id"), filter.getEmplacementId()));
        }

        if (filter.getDepotId() != null) {
            spec = spec.and((root, query, cb) -> 
                    cb.equal(root.get("emplacement").get("depot").get("id"), filter.getDepotId()));
        }

        if (filter.getLotId() != null) {
            spec = spec.and((root, query, cb) -> 
                    cb.equal(root.get("lot").get("id"), filter.getLotId()));
        }

        if (filter.getCodeLot() != null && !filter.getCodeLot().isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                    cb.like(cb.lower(root.get("codeLot")), "%" + filter.getCodeLot().toLowerCase() + "%"));
        }

        if (filter.getStatut() != null && !filter.getStatut().isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                    cb.equal(root.get("statut"), filter.getStatut()));
        }

        if (Boolean.TRUE.equals(filter.getStockDisponible())) {
            spec = spec.and((root, query, cb) -> 
                    cb.and(
                            cb.greaterThan(
                                    cb.diff(root.get("quantite"), cb.coalesce(root.get("quantiteReservee"), 0)), 
                                    0),
                            cb.notEqual(root.get("statut"), "BLOQUE"),
                            cb.or(
                                    cb.isNull(root.get("dateDlc")),
                                    cb.greaterThanOrEqualTo(root.get("dateDlc"), LocalDate.now())
                            )
                    ));
        }

        if (Boolean.TRUE.equals(filter.getStockReserve())) {
            spec = spec.and((root, query, cb) -> 
                    cb.greaterThan(root.get("quantiteReservee"), 0));
        }

        if (Boolean.TRUE.equals(filter.getStockExpire())) {
            spec = spec.and((root, query, cb) -> 
                    cb.lessThan(root.get("dateDlc"), LocalDate.now()));
        }

        if (Boolean.TRUE.equals(filter.getStockProcheDlc())) {
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusDays(30); // 30 jours par defaut
            spec = spec.and((root, query, cb) -> 
                    cb.and(
                            cb.greaterThanOrEqualTo(root.get("dateDlc"), startDate),
                            cb.lessThanOrEqualTo(root.get("dateDlc"), endDate)
                    ));
        }

        if (Boolean.TRUE.equals(filter.getStockBas())) {
            spec = spec.and((root, query, cb) -> {
                // Stock bas = quantite <= seuil alerte du produit
                return cb.lessThanOrEqualTo(
                        root.get("quantite"), 
                        cb.coalesce(root.get("produit").get("seuilAlerte"), 0)
                );
            });
        }

        if (Boolean.TRUE.equals(filter.getStockBloque())) {
            spec = spec.and((root, query, cb) -> 
                    cb.equal(root.get("statut"), "BLOQUE"));
        }

        return stockRepository.findAll(spec);
    }

    // Stock disponible vs reserve
    public List<Stock> findStockDisponible() {
        return stockRepository.findStockDisponible();
    }

    public List<Stock> findStockReserve() {
        return stockRepository.findStockReserve();
    }

    public List<Stock> findStockExpire() {
        return stockRepository.findStockExpire(LocalDate.now());
    }

    public List<Stock> findStockProcheDlc(int joursAvant) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(joursAvant);
        return stockRepository.findStockProcheDlc(startDate, endDate);
    }

    public List<Stock> findStockBas() {
        return stockRepository.findStockBas();
    }

    public List<Stock> findStockCritique() {
        return stockRepository.findStockCritique();
    }

    // FIFO / FEFO / LIFO
    public List<Stock> findByProduitFifo(Long produitId) {
        return stockRepository.findByProduitFifo(produitId);
    }

    public List<Stock> findByProduitFefo(Long produitId) {
        return stockRepository.findByProduitFefo(produitId);
    }

    public List<Stock> findByProduitLifo(Long produitId) {
        return stockRepository.findByProduitLifo(produitId);
    }

    public List<Stock> findByProduitSelonMethode(Long produitId, MethodeSortie methode) {
        switch (methode) {
            case FEFO:
                return findByProduitFefo(produitId);
            case LIFO:
                return findByProduitLifo(produitId);
            case FIFO:
            default:
                return findByProduitFifo(produitId);
        }
    }

    public List<Stock> findByProduitSelonMethodeProduit(Long produitId) {
        Produit produit = produitRepository.findById(produitId).orElse(null);
        if (produit == null) return List.of();
        
        MethodeSortie methode = produit.getMethodeSortie();
        if (methode == null) methode = MethodeSortie.FIFO;
        
        // Si gestion DLC active et methode FIFO, utiliser FEFO par defaut
        if (Boolean.TRUE.equals(produit.getGestionDlc()) && methode == MethodeSortie.FIFO) {
            methode = MethodeSortie.FEFO;
        }
        
        return findByProduitSelonMethode(produitId, methode);
    }

    // Statistiques
    public StockStatistiquesDto getStatistiques() {
        return StockStatistiquesDto.builder()
                .totalStocks(stockRepository.count())
                .stocksDisponibles(stockRepository.countByStatut("DISPONIBLE"))
                .stocksReserves(stockRepository.findStockReserve().size())
                .stocksBloques(stockRepository.countByStatut("BLOQUE"))
                .stocksExpires(stockRepository.countExpires())
                .stocksProcheDlc(stockRepository.countProcheDlc(LocalDate.now().plusDays(30)))
                .stocksBas(stockRepository.countStockBas())
                .stocksCritiques(stockRepository.countStockCritique())
                .quantiteTotale(stockRepository.getTotalQuantite())
                .quantiteReservee(stockRepository.getTotalQuantiteReservee())
                .valeurTotaleStock(stockRepository.getTotalValeurStock())
                .totalProduits(produitRepository.count())
                .totalDepots(depotRepository.countActifs())
                .totalEmplacements(emplacementRepository.count())
                .totalLots(lotRepository.count())
                .build();
    }

    // Blocage automatique des stocks expires
    public void bloquerStocksExpires() {
        List<Stock> stocksExpires = findStockExpire();
        for (Stock stock : stocksExpires) {
            if (!"BLOQUE".equals(stock.getStatut())) {
                stock.setStatut("BLOQUE");
                stockRepository.save(stock);
            }
        }
    }

    /**
     * Calcule l'etat d'un stock a une date donnee (quantite, emplacement, depot)
     */
    public StockSnapshotDto getStockSnapshotAtDate(Long stockId, LocalDate date) {
        List<EmplacementStock> emplacements = emplacementStockRepository.findByStockIdBeforeDate(stockId, date);
        
        Long idEmplacement = null;
        Long idDepot = null;
        
        if (!emplacements.isEmpty()) {
            EmplacementStock dernierEmplacement = emplacements.get(0);
            idEmplacement = dernierEmplacement.getEmplacement().getId();
            idDepot = dernierEmplacement.getEmplacement().getDepot().getId();
        }

        List<MvtStock> mouvements = mvtStockRepository.findByStockIdBeforeDate(stockId, date);
        
        if (mouvements.isEmpty() && emplacements.isEmpty()) {
            return null;
        }

        int quantite = 0;
        
        for (MvtStock mvt : mouvements) {
            String typeLibelle = mvt.getMvtStockType().getLibelle();
            int qte = mvt.getQuantite() != null ? mvt.getQuantite() : 0;
            String t = typeLibelle != null ? typeLibelle.toLowerCase() : "";

            switch (t) {
                case "entree":
                    quantite += qte;
                    break;
                case "sortie":
                    quantite -= qte;
                    break;
                case "transfert":
                    break;
                case "ajustement":
                    quantite += qte;
                    break;
                default:
                    quantite += qte;
                    break;
            }
        }

        return StockSnapshotDto.builder()
                .idStock(stockId)
                .idDepot(idDepot)
                .idEmplacement(idEmplacement)
                .quantite(quantite)
                .date(date)
                .build();
    }

    // Conversion DTO
    public StockDto toDto(Stock stock) {
        boolean stockBas = false;
        boolean stockCritique = false;
        
        if (stock.getProduit() != null) {
            if (stock.getProduit().getSeuilCritique() != null && 
                stock.getQuantite() != null &&
                stock.getQuantite() <= stock.getProduit().getSeuilCritique()) {
                stockCritique = true;
            } else if (stock.getProduit().getSeuilAlerte() != null && 
                       stock.getQuantite() != null &&
                       stock.getQuantite() <= stock.getProduit().getSeuilAlerte()) {
                stockBas = true;
            }
        }

        boolean procheDlc = false;
        if (stock.getDateDlc() != null && stock.getProduit() != null) {
            int delai = stock.getProduit().getDelaiAlerteDlc() != null ? 
                    stock.getProduit().getDelaiAlerteDlc() : 30;
            procheDlc = stock.getDateDlc().minusDays(delai).isBefore(LocalDate.now()) && 
                        !stock.isExpire();
        }

        return StockDto.builder()
                .id(stock.getId())
                .codeLot(stock.getCodeLot())
                .dateDlc(stock.getDateDlc())
                .dateDluo(stock.getDateDluo())
                .quantite(stock.getQuantite())
                .quantiteReservee(stock.getQuantiteReservee())
                .quantiteDisponible(stock.getQuantiteDisponible())
                .prixUnitaire(stock.getPrixUnitaire())
                .valeurStock(stock.getValeurStock())
                .statut(stock.getStatut())
                .produitId(stock.getProduit() != null ? stock.getProduit().getId() : null)
                .produitCode(stock.getProduit() != null ? stock.getProduit().getCode() : null)
                .produitLibelle(stock.getProduit() != null ? stock.getProduit().getLibelle() : null)
                .uniteLibelle(stock.getProduit() != null && stock.getProduit().getUnite() != null ? 
                        stock.getProduit().getUnite().getLibelle() : null)
                .lotId(stock.getLot() != null ? stock.getLot().getId() : null)
                .numeroLot(stock.getLot() != null ? stock.getLot().getCodeLot() : null)
                .emplacementId(stock.getEmplacement() != null ? stock.getEmplacement().getId() : null)
                .emplacementCode(stock.getEmplacement() != null ? stock.getEmplacement().getCode() : null)
                .depotId(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null ? 
                        stock.getEmplacement().getDepot().getId() : null)
                .depotNom(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null ? 
                        stock.getEmplacement().getDepot().getNom() : null)
                .siteLibelle(stock.getEmplacement() != null && stock.getEmplacement().getDepot() != null &&
                        stock.getEmplacement().getDepot().getSite() != null ?
                        stock.getEmplacement().getDepot().getSite().getLibelle() : null)
                .expire(stock.isExpire())
                .procheDlc(procheDlc)
                .stockBas(stockBas)
                .stockCritique(stockCritique)
                .build();
    }

    public List<StockDto> toDtoList(List<Stock> stocks) {
        return stocks.stream().map(this::toDto).collect(Collectors.toList());
    }
}
