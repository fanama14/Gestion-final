package com.gestion.repository;

import com.gestion.entity.EmplacementStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmplacementStockRepository extends JpaRepository<EmplacementStock, Long> {
    
    List<EmplacementStock> findByStockId(Long stockId);
    
    @Query("SELECT es FROM EmplacementStock es WHERE es.stock.id = :stockId AND es.dateCreation <= :date ORDER BY es.dateCreation DESC, es.id DESC")
    List<EmplacementStock> findByStockIdBeforeDate(@Param("stockId") Long stockId, @Param("date") LocalDate date);
    
    @Query("SELECT es FROM EmplacementStock es WHERE es.stock.id = :stockId ORDER BY es.dateCreation DESC, es.id DESC LIMIT 1")
    Optional<EmplacementStock> findLatestByStockId(@Param("stockId") Long stockId);
}
