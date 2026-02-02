package com.gestion.repository;

import com.gestion.entity.Lot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LotRepository extends JpaRepository<Lot, Long> {
    
    Optional<Lot> findByCodeLot(String codeLot);
    
    List<Lot> findByProduitId(Long produitId);
    
    List<Lot> findByProduitIdAndEstBloqueFalse(Long produitId);
    
    List<Lot> findByEstBloqueTrue();
    
    List<Lot> findByEstBloqueFalse();
    
    List<Lot> findByCodeLotContainingIgnoreCase(String codeLot);
    
    List<Lot> findByFournisseurId(Long fournisseurId);
    
    @Query("SELECT l FROM Lot l WHERE l.dateDlc IS NOT NULL AND l.dateDlc < :date AND l.estBloque = false")
    List<Lot> findExpiredLots(@Param("date") LocalDate date);
    
    @Query("SELECT l FROM Lot l WHERE l.dateDlc IS NOT NULL AND l.dateDlc BETWEEN :startDate AND :endDate AND l.estBloque = false")
    List<Lot> findLotsExpiringBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT l FROM Lot l WHERE l.produit.id = :produitId AND l.estBloque = false ORDER BY " +
           "CASE WHEN l.dateDlc IS NOT NULL THEN l.dateDlc ELSE l.dateReception END ASC")
    List<Lot> findByProduitOrderByFefo(@Param("produitId") Long produitId);
    
    @Query("SELECT l FROM Lot l WHERE l.produit.id = :produitId AND l.estBloque = false ORDER BY l.dateReception ASC")
    List<Lot> findByProduitOrderByFifo(@Param("produitId") Long produitId);
    
    @Query("SELECT l FROM Lot l WHERE l.produit.id = :produitId AND l.estBloque = false ORDER BY l.dateReception DESC")
    List<Lot> findByProduitOrderByLifo(@Param("produitId") Long produitId);
    
    @Query("SELECT COUNT(l) FROM Lot l WHERE l.estBloque = true")
    long countBloques();
    
    @Query("SELECT COUNT(l) FROM Lot l WHERE l.dateDlc IS NOT NULL AND l.dateDlc < CURRENT_DATE")
    long countExpires();
}
