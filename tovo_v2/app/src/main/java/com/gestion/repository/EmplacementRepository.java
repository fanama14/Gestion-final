package com.gestion.repository;

import com.gestion.entity.Emplacement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmplacementRepository extends JpaRepository<Emplacement, Long> {
    
    List<Emplacement> findByDepotId(Long depotId);
    
    List<Emplacement> findByEstActifTrue();
    
    List<Emplacement> findByDepotIdAndEstActifTrue(Long depotId);
    
    Optional<Emplacement> findByCode(String code);
    
    @Query("SELECT e FROM Emplacement e WHERE e.depot.site.id = :siteId")
    List<Emplacement> findBySiteId(@Param("siteId") Long siteId);
    
    List<Emplacement> findByTypeEmplacement(String typeEmplacement);
    
    @Query("SELECT e FROM Emplacement e WHERE e.depot.id = :depotId AND e.typeEmplacement = :type AND e.estActif = true")
    List<Emplacement> findByDepotIdAndType(@Param("depotId") Long depotId, @Param("type") String type);
    
    @Query("SELECT COUNT(e) FROM Emplacement e WHERE e.depot.id = :depotId")
    long countByDepotId(@Param("depotId") Long depotId);
    
    @Query("SELECT COUNT(e) FROM Emplacement e WHERE e.depot.id = :depotId AND e.estActif = true")
    long countActifsByDepotId(@Param("depotId") Long depotId);
    
    @Query("SELECT e FROM Emplacement e WHERE e.allee = :allee AND e.depot.id = :depotId")
    List<Emplacement> findByAlleeAndDepotId(@Param("allee") String allee, @Param("depotId") Long depotId);
}
