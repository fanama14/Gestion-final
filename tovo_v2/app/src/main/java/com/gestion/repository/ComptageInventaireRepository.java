package com.gestion.repository;

import com.gestion.entity.CampagneInventaire;
import com.gestion.entity.ComptageInventaire;
import com.gestion.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComptageInventaireRepository extends JpaRepository<ComptageInventaire, Long> {
    
    List<ComptageInventaire> findByCampagne(CampagneInventaire campagne);
    
    List<ComptageInventaire> findByCampagneId(Long campagneId);
    
    Optional<ComptageInventaire> findByCampagneAndStock(CampagneInventaire campagne, Stock stock);
    
    boolean existsByCampagneAndStock(CampagneInventaire campagne, Stock stock);
    
    long countByCampagne(CampagneInventaire campagne);
    
    long countByCampagneAndQuantiteReelleIsNotNull(CampagneInventaire campagne);
}
