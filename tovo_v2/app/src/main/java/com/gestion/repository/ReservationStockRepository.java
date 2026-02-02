package com.gestion.repository;

import com.gestion.entity.ReservationStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationStockRepository extends JpaRepository<ReservationStock, Long> {
    
    List<ReservationStock> findByEstActifTrue();
    
    List<ReservationStock> findByFactureProformaId(Long factureProformaId);
    
    List<ReservationStock> findByMvtStockId(Long mvtStockId);
    
    List<ReservationStock> findAllByOrderByDateCreationDesc();
}
