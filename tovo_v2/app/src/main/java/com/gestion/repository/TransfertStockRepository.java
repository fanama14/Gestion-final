package com.gestion.repository;

import com.gestion.entity.TransfertStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransfertStockRepository extends JpaRepository<TransfertStock, Long> {
    
    Optional<TransfertStock> findByReference(String reference);
    
    List<TransfertStock> findByStatut(String statut);
    
    List<TransfertStock> findByStockId(Long stockId);
    
    List<TransfertStock> findByUtilisateurId(Long utilisateurId);
    
    @Query("SELECT t FROM TransfertStock t WHERE t.emplacementSource.id = :emplacementId OR t.emplacementDestination.id = :emplacementId")
    List<TransfertStock> findByEmplacement(@Param("emplacementId") Long emplacementId);
    
    @Query("SELECT t FROM TransfertStock t WHERE t.emplacementSource.depot.id = :depotId OR t.emplacementDestination.depot.id = :depotId")
    List<TransfertStock> findByDepot(@Param("depotId") Long depotId);
    
    @Query("SELECT t FROM TransfertStock t WHERE t.dateTransfert BETWEEN :startDate AND :endDate ORDER BY t.dateTransfert DESC")
    List<TransfertStock> findByDateTransfertBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    List<TransfertStock> findAllByOrderByDateTransfertDesc();
    
    @Query("SELECT COUNT(t) FROM TransfertStock t WHERE t.statut = :statut")
    long countByStatut(@Param("statut") String statut);
}
