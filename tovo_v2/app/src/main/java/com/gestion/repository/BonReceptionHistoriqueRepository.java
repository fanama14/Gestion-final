package com.gestion.repository;

import com.gestion.entity.BonReceptionHistorique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BonReceptionHistoriqueRepository extends JpaRepository<BonReceptionHistorique, Long> {
    
    List<BonReceptionHistorique> findByBonReceptionIdOrderByDateActionDesc(Long bonReceptionId);
    
    List<BonReceptionHistorique> findByBonReceptionId(Long bonReceptionId);
    
    List<BonReceptionHistorique> findByAction(String action);
}
