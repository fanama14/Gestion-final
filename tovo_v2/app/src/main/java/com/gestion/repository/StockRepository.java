package com.gestion.repository;

import com.gestion.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long>, JpaSpecificationExecutor<Stock> {
    
    List<Stock> findByProduitId(Long produitId);
    
    List<Stock> findByProduitIdOrderByDateCreationAsc(Long produitId);
    
    @Query("SELECT s FROM Stock s WHERE s.quantite > 0")
    List<Stock> findAllWithPositiveQuantity();
    
    @Query("SELECT SUM(s.quantite) FROM Stock s WHERE s.produit.id = :produitId")
    Integer getTotalQuantityByProduit(@Param("produitId") Long produitId);

    @Query("SELECT DISTINCT s FROM Stock s " +
           "JOIN s.emplacementStocks es " +
           "JOIN es.emplacement e " +
           "WHERE e.depot.id IN :depotIds")
    List<Stock> findByDepotsIds(@Param("depotIds") List<Long> depotIds);

    @Query("SELECT DISTINCT s FROM Stock s " +
           "JOIN s.emplacementStocks es " +
           "JOIN es.emplacement e " +
           "WHERE e.depot.id IN :depotIds AND s.produit.id IN :produitIds")
    List<Stock> findByDepotsIdsAndProduitIds(@Param("depotIds") List<Long> depotIds, @Param("produitIds") List<Long> produitIds);
    
    // Requetes pour filtrage multicritere
    @Query("SELECT s FROM Stock s WHERE s.emplacement.id = :emplacementId")
    List<Stock> findByEmplacementId(@Param("emplacementId") Long emplacementId);
    
    @Query("SELECT s FROM Stock s WHERE s.emplacement.depot.id = :depotId")
    List<Stock> findByDepotId(@Param("depotId") Long depotId);
    
    @Query("SELECT s FROM Stock s WHERE s.lot.id = :lotId")
    List<Stock> findByLotId(@Param("lotId") Long lotId);
    
    @Query("SELECT s FROM Stock s WHERE s.statut = :statut")
    List<Stock> findByStatut(@Param("statut") String statut);
    
    // Stock disponible (quantite - reservee > 0)
    @Query("SELECT s FROM Stock s WHERE (s.quantite - COALESCE(s.quantiteReservee, 0)) > 0 AND s.statut = 'DISPONIBLE'")
    List<Stock> findStockDisponible();
    
    // Stock reserve
    @Query("SELECT s FROM Stock s WHERE s.quantiteReservee > 0")
    List<Stock> findStockReserve();
    
    // Stock expire
    @Query("SELECT s FROM Stock s WHERE s.dateDlc IS NOT NULL AND s.dateDlc < :date")
    List<Stock> findStockExpire(@Param("date") LocalDate date);
    
    // Stock proche DLC
    @Query("SELECT s FROM Stock s WHERE s.dateDlc IS NOT NULL AND s.dateDlc BETWEEN :startDate AND :endDate")
    List<Stock> findStockProcheDlc(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // FIFO: trie par date creation
    @Query("SELECT s FROM Stock s WHERE s.produit.id = :produitId AND (s.quantite - COALESCE(s.quantiteReservee, 0)) > 0 AND s.statut = 'DISPONIBLE' ORDER BY s.dateCreation ASC")
    List<Stock> findByProduitFifo(@Param("produitId") Long produitId);
    
    // FEFO: trie par DLC
    @Query("SELECT s FROM Stock s WHERE s.produit.id = :produitId AND (s.quantite - COALESCE(s.quantiteReservee, 0)) > 0 AND s.statut = 'DISPONIBLE' ORDER BY COALESCE(s.dateDlc, CAST('9999-12-31' AS date)) ASC")
    List<Stock> findByProduitFefo(@Param("produitId") Long produitId);
    
    // LIFO: trie par date creation descendant
    @Query("SELECT s FROM Stock s WHERE s.produit.id = :produitId AND (s.quantite - COALESCE(s.quantiteReservee, 0)) > 0 AND s.statut = 'DISPONIBLE' ORDER BY s.dateCreation DESC")
    List<Stock> findByProduitLifo(@Param("produitId") Long produitId);
    
    // Statistiques
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.statut = :statut")
    long countByStatut(@Param("statut") String statut);
    
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.dateDlc IS NOT NULL AND s.dateDlc < CURRENT_DATE")
    long countExpires();
    
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.dateDlc IS NOT NULL AND s.dateDlc BETWEEN CURRENT_DATE AND :endDate")
    long countProcheDlc(@Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(s.quantite) FROM Stock s")
    Integer getTotalQuantite();
    
    @Query("SELECT SUM(s.quantiteReservee) FROM Stock s")
    Integer getTotalQuantiteReservee();
    
    //@Query("SELECT SUM(s.valeurStock) FROM Stock s WHERE s.statut = 'DISPONIBLE'")
    @Query("SELECT SUM(s.valeurStock) FROM Stock s")
    java.math.BigDecimal getTotalValeurStock();
    
    // Stock bas et critique
    @Query("SELECT s FROM Stock s WHERE s.produit.seuilAlerte IS NOT NULL AND s.quantite <= s.produit.seuilAlerte AND s.quantite > COALESCE(s.produit.seuilCritique, 0)")
    List<Stock> findStockBas();
    
    @Query("SELECT s FROM Stock s WHERE s.produit.seuilCritique IS NOT NULL AND s.quantite <= s.produit.seuilCritique")
    List<Stock> findStockCritique();
    
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.produit.seuilAlerte IS NOT NULL AND s.quantite <= s.produit.seuilAlerte")
    long countStockBas();
    
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.produit.seuilCritique IS NOT NULL AND s.quantite <= s.produit.seuilCritique")
    long countStockCritique();
    
    List<Stock> findByCodeLotContainingIgnoreCase(String codeLot);
}
