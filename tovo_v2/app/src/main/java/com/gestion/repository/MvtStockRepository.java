package com.gestion.repository;

import com.gestion.entity.MvtStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MvtStockRepository extends JpaRepository<MvtStock, Long> {
    
    List<MvtStock> findByStockId(Long stockId);
    
    List<MvtStock> findAllByOrderByDateCreationDesc();
    
    @Query("SELECT m FROM MvtStock m WHERE m.stock.id = :stockId AND m.dateCreation <= :date ORDER BY m.dateCreation ASC")
    List<MvtStock> findByStockIdBeforeDate(@Param("stockId") Long stockId, @Param("date") LocalDate date);
    
    // Recherche par type de mouvement
    List<MvtStock> findByMvtStockTypeId(Long mvtStockTypeId);
    
    @Query("SELECT m FROM MvtStock m WHERE LOWER(m.mvtStockType.libelle) = LOWER(:typeLibelle)")
    List<MvtStock> findByTypeLibelle(@Param("typeLibelle") String typeLibelle);
    
    // Recherche par utilisateur
    List<MvtStock> findByUtilisateurId(Long utilisateurId);
    
    // Recherche par produit
    @Query("SELECT m FROM MvtStock m WHERE m.stock.produit.id = :produitId ORDER BY m.dateCreation DESC")
    List<MvtStock> findByProduitId(@Param("produitId") Long produitId);
    
    // Recherche par lot
    @Query("SELECT m FROM MvtStock m WHERE m.stock.lot.id = :lotId ORDER BY m.dateCreation DESC")
    List<MvtStock> findByLotId(@Param("lotId") Long lotId);
    
    // Recherche par date
    @Query("SELECT m FROM MvtStock m WHERE m.dateCreation BETWEEN :startDate AND :endDate ORDER BY m.dateCreation DESC")
    List<MvtStock> findByDateCreationBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT m FROM MvtStock m WHERE m.dateHeureCreation BETWEEN :startDateTime AND :endDateTime ORDER BY m.dateHeureCreation DESC")
    List<MvtStock> findByDateHeureCreationBetween(@Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);
    
    // Recherche par emplacement
    @Query("SELECT m FROM MvtStock m WHERE m.emplacementSource.id = :emplacementId OR m.emplacementDestination.id = :emplacementId ORDER BY m.dateCreation DESC")
    List<MvtStock> findByEmplacementId(@Param("emplacementId") Long emplacementId);
    
    // Recherche par depot
    @Query("SELECT m FROM MvtStock m WHERE m.emplacementSource.depot.id = :depotId OR m.emplacementDestination.depot.id = :depotId ORDER BY m.dateCreation DESC")
    List<MvtStock> findByDepotId(@Param("depotId") Long depotId);
    
    // Statistiques
    @Query("SELECT COUNT(m) FROM MvtStock m WHERE m.dateCreation = :date")
    long countByDate(@Param("date") LocalDate date);
    
    @Query("SELECT COUNT(m) FROM MvtStock m WHERE m.dateCreation BETWEEN :startDate AND :endDate")
    long countByDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT m.mvtStockType.libelle, COUNT(m) FROM MvtStock m GROUP BY m.mvtStockType.libelle")
    List<Object[]> countByType();
    
    // Recherche avancee - sans dates
    @Query("SELECT m FROM MvtStock m WHERE " +
           "(:produitId IS NULL OR m.stock.produit.id = :produitId) AND " +
           "(:lotId IS NULL OR m.stock.lot.id = :lotId) AND " +
           "(:typeId IS NULL OR m.mvtStockType.id = :typeId) AND " +
           "(:utilisateurId IS NULL OR m.utilisateur.id = :utilisateurId) " +
           "ORDER BY m.dateCreation DESC")
    List<MvtStock> searchMouvementsSansDates(
            @Param("produitId") Long produitId,
            @Param("lotId") Long lotId,
            @Param("typeId") Long typeId,
            @Param("utilisateurId") Long utilisateurId
    );
    
    // Recherche avancee - avec date debut uniquement
    @Query("SELECT m FROM MvtStock m WHERE " +
           "(:produitId IS NULL OR m.stock.produit.id = :produitId) AND " +
           "(:lotId IS NULL OR m.stock.lot.id = :lotId) AND " +
           "(:typeId IS NULL OR m.mvtStockType.id = :typeId) AND " +
           "(:utilisateurId IS NULL OR m.utilisateur.id = :utilisateurId) AND " +
           "m.dateCreation >= :startDate " +
           "ORDER BY m.dateCreation DESC")
    List<MvtStock> searchMouvementsAvecDateDebut(
            @Param("produitId") Long produitId,
            @Param("lotId") Long lotId,
            @Param("typeId") Long typeId,
            @Param("utilisateurId") Long utilisateurId,
            @Param("startDate") LocalDate startDate
    );
    
    // Recherche avancee - avec date fin uniquement
    @Query("SELECT m FROM MvtStock m WHERE " +
           "(:produitId IS NULL OR m.stock.produit.id = :produitId) AND " +
           "(:lotId IS NULL OR m.stock.lot.id = :lotId) AND " +
           "(:typeId IS NULL OR m.mvtStockType.id = :typeId) AND " +
           "(:utilisateurId IS NULL OR m.utilisateur.id = :utilisateurId) AND " +
           "m.dateCreation <= :endDate " +
           "ORDER BY m.dateCreation DESC")
    List<MvtStock> searchMouvementsAvecDateFin(
            @Param("produitId") Long produitId,
            @Param("lotId") Long lotId,
            @Param("typeId") Long typeId,
            @Param("utilisateurId") Long utilisateurId,
            @Param("endDate") LocalDate endDate
    );
    
    // Recherche avancee - avec les deux dates
    @Query("SELECT m FROM MvtStock m WHERE " +
           "(:produitId IS NULL OR m.stock.produit.id = :produitId) AND " +
           "(:lotId IS NULL OR m.stock.lot.id = :lotId) AND " +
           "(:typeId IS NULL OR m.mvtStockType.id = :typeId) AND " +
           "(:utilisateurId IS NULL OR m.utilisateur.id = :utilisateurId) AND " +
           "m.dateCreation >= :startDate AND m.dateCreation <= :endDate " +
           "ORDER BY m.dateCreation DESC")
    List<MvtStock> searchMouvementsAvecDates(
            @Param("produitId") Long produitId,
            @Param("lotId") Long lotId,
            @Param("typeId") Long typeId,
            @Param("utilisateurId") Long utilisateurId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    // Reference
    @Query("SELECT m FROM MvtStock m WHERE m.reference LIKE %:reference%")
    List<MvtStock> findByReferenceContaining(@Param("reference") String reference);
    
    @Query("SELECT m FROM MvtStock m WHERE m.documentReference = :documentReference")
    List<MvtStock> findByDocumentReference(@Param("documentReference") String documentReference);
}
