package com.gestion.repository;

import com.gestion.entity.BonCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BonCommandeRepository extends JpaRepository<BonCommande, Long> {
    List<BonCommande> findByStatut(Integer statut);
    List<BonCommande> findByFournisseurId(Long fournisseurId);
    List<BonCommande> findAllByOrderByDateCreationDesc();
    
    @Query(value = "SELECT * FROM bon_commande bc WHERE " +
           "(:fournisseurId IS NULL OR bc.id_fournisseur = :fournisseurId) AND " +
           "(:dateDebut IS NULL OR bc.date_creation >= TO_DATE(:dateDebut, 'YYYY-MM-DD')) AND " +
           "(:dateFin IS NULL OR bc.date_creation <= TO_DATE(:dateFin, 'YYYY-MM-DD')) AND " +
           "(:statut IS NULL OR bc.statut = :statut) " +
           "ORDER BY " +
           "CASE WHEN :orderBy = 'id_asc' THEN bc.id_bon_commande END ASC, " +
           "CASE WHEN :orderBy = 'id_desc' THEN bc.id_bon_commande END DESC, " +
           "CASE WHEN :orderBy IS NULL OR :orderBy = 'date_desc' THEN bc.date_creation END DESC, " +
           "CASE WHEN :orderBy = 'date_asc' THEN bc.date_creation END ASC",
           countQuery = "SELECT COUNT(*) FROM bon_commande bc WHERE " +
           "(:fournisseurId IS NULL OR bc.id_fournisseur = :fournisseurId) AND " +
           "(:dateDebut IS NULL OR bc.date_creation >= TO_DATE(:dateDebut, 'YYYY-MM-DD')) AND " +
           "(:dateFin IS NULL OR bc.date_creation <= TO_DATE(:dateFin, 'YYYY-MM-DD')) AND " +
           "(:statut IS NULL OR bc.statut = :statut)",
           nativeQuery = true)
    Page<BonCommande> findWithFilters(@Param("fournisseurId") Long fournisseurId,
                                     @Param("dateDebut") String dateDebut,
                                     @Param("dateFin") String dateFin,
                                     @Param("statut") Integer statut,
                                     @Param("orderBy") String orderBy,
                                     Pageable pageable);
}
