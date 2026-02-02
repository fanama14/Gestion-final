package com.gestion.repository;

import com.gestion.entity.CampagneInventaire;
import com.gestion.entity.Depot;
import com.gestion.entity.StatutCampagne;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CampagneInventaireRepository extends JpaRepository<CampagneInventaire, Long> {
    
    List<CampagneInventaire> findByStatut(StatutCampagne statut);
    
    @Query("SELECT c FROM CampagneInventaire c WHERE c.statut.libelle = :statutLibelle")
    List<CampagneInventaire> findByStatutLibelle(@Param("statutLibelle") String statutLibelle);
    
    @Query("SELECT c FROM CampagneInventaire c JOIN c.depots d WHERE d = :depot AND c.statut.libelle = 'OUVERT'")
    List<CampagneInventaire> findCampagnesOuvertesByDepot(@Param("depot") Depot depot);
    
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CampagneInventaire c JOIN c.depots d WHERE d.id = :depotId AND c.statut.libelle = 'OUVERT'")
    boolean existsCampagneOuverteForDepot(@Param("depotId") Long depotId);
    
    List<CampagneInventaire> findAllByOrderByDateCreationDesc();
}
