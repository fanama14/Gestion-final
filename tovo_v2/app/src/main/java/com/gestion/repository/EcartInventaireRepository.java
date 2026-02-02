package com.gestion.repository;

import com.gestion.entity.CampagneInventaire;
import com.gestion.entity.EcartInventaire;
import com.gestion.entity.StatutEcart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EcartInventaireRepository extends JpaRepository<EcartInventaire, Long> {
    
    @Query("SELECT e FROM EcartInventaire e WHERE e.comptage.campagne = :campagne")
    List<EcartInventaire> findByCampagne(@Param("campagne") CampagneInventaire campagne);
    
    @Query("SELECT e FROM EcartInventaire e WHERE e.comptage.campagne.id = :campagneId")
    List<EcartInventaire> findByCampagneId(@Param("campagneId") Long campagneId);
    
    List<EcartInventaire> findByStatut(StatutEcart statut);
    
    @Query("SELECT e FROM EcartInventaire e WHERE e.statut.libelle = :statutLibelle")
    List<EcartInventaire> findByStatutLibelle(@Param("statutLibelle") String statutLibelle);
    
    @Query("SELECT e FROM EcartInventaire e WHERE e.ecart <> 0")
    List<EcartInventaire> findAllWithEcart();
    
    @Query("SELECT DISTINCT e FROM EcartInventaire e " +
           "LEFT JOIN FETCH e.comptage c " +
           "LEFT JOIN FETCH c.stock s " +
           "LEFT JOIN FETCH s.produit p " +
           "LEFT JOIN FETCH e.statut " +
           "LEFT JOIN FETCH e.ajustement " +
           "WHERE c.campagne.id = :campagneId AND e.ecart <> 0")
    List<EcartInventaire> findByCampagneIdWithEcart(@Param("campagneId") Long campagneId);
}
