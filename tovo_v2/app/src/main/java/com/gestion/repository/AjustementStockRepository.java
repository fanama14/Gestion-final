package com.gestion.repository;

import com.gestion.entity.AjustementStock;
import com.gestion.entity.StatutAjustement;
import com.gestion.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AjustementStockRepository extends JpaRepository<AjustementStock, Long> {
    
    List<AjustementStock> findByStatut(StatutAjustement statut);
    
    @Query("SELECT a FROM AjustementStock a WHERE a.statut.libelle = :statutLibelle")
    List<AjustementStock> findByStatutLibelle(@Param("statutLibelle") String statutLibelle);
    
    List<AjustementStock> findByProposePar(Utilisateur utilisateur);
    
    List<AjustementStock> findByValideePar(Utilisateur utilisateur);
    
    @Query("SELECT a FROM AjustementStock a WHERE a.ecart.comptage.campagne.id = :campagneId")
    List<AjustementStock> findByCampagneId(@Param("campagneId") Long campagneId);
    
    @Query("SELECT a FROM AjustementStock a WHERE a.statut.libelle = 'PROPOSÉ' ORDER BY a.dateProposition DESC")
    List<AjustementStock> findAjustementsEnAttente();
    
    List<AjustementStock> findAllByOrderByDatePropositionDesc();
}
