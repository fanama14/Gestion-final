package com.gestion.repository;

import com.gestion.entity.Depot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepotRepository extends JpaRepository<Depot, Long> {
    
    List<Depot> findBySiteId(Long siteId);
    
    List<Depot> findByEstActifTrue();
    
    List<Depot> findBySiteIdAndEstActifTrue(Long siteId);
    
    Optional<Depot> findByCode(String code);
    
    Optional<Depot> findByEstPrincipalTrue();
    
    @Query("SELECT d FROM Depot d WHERE d.site.id = :siteId AND d.estPrincipal = true")
    Optional<Depot> findPrincipalBySiteId(@Param("siteId") Long siteId);
    
    @Query("SELECT COUNT(d) FROM Depot d WHERE d.estActif = true")
    long countActifs();
    
    @Query("SELECT d FROM Depot d LEFT JOIN FETCH d.emplacements WHERE d.id = :id")
    Optional<Depot> findByIdWithEmplacements(@Param("id") Long id);
}
