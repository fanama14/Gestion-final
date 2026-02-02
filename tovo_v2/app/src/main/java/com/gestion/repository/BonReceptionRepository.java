package com.gestion.repository;

import com.gestion.entity.BonReception;
import com.gestion.entity.BonCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BonReceptionRepository extends JpaRepository<BonReception, Long> {
    List<BonReception> findByBonCommandeId(Long bonCommandeId);
    List<BonReception> findAllByOrderByDateCreationDesc();
    Optional<BonReception> findByBonCommande(BonCommande bonCommande);
    
    // Nouvelles méthodes pour gestion des écarts
    List<BonReception> findByStatut(String statut);
    List<BonReception> findByStatutOrderByDateCreationDesc(String statut);
    long countByStatut(String statut);
    
    @Query(value = "SELECT * FROM bon_reception br WHERE " +
           "(:bonCommandeId IS NULL OR br.id_bon_commande = :bonCommandeId) AND " +
           "(:dateDebut IS NULL OR br.date_creation >= TO_DATE(:dateDebut, 'YYYY-MM-DD')) AND " +
           "(:dateFin IS NULL OR br.date_creation <= TO_DATE(:dateFin, 'YYYY-MM-DD')) AND " +
           "(:statut IS NULL OR br.statut = :statut) " +
           "ORDER BY " +
           "CASE WHEN :orderBy = 'id_asc' THEN br.id_bon_de_reception END ASC, " +
           "CASE WHEN :orderBy = 'id_desc' THEN br.id_bon_de_reception END DESC, " +
           "CASE WHEN :orderBy IS NULL OR :orderBy = 'date_desc' THEN br.date_creation END DESC, " +
           "CASE WHEN :orderBy = 'date_asc' THEN br.date_creation END ASC",
           countQuery = "SELECT COUNT(*) FROM bon_reception br WHERE " +
           "(:bonCommandeId IS NULL OR br.id_bon_commande = :bonCommandeId) AND " +
           "(:dateDebut IS NULL OR br.date_creation >= TO_DATE(:dateDebut, 'YYYY-MM-DD')) AND " +
           "(:dateFin IS NULL OR br.date_creation <= TO_DATE(:dateFin, 'YYYY-MM-DD')) AND " +
           "(:statut IS NULL OR br.statut = :statut)",
           nativeQuery = true)
    Page<BonReception> findWithFilters(@Param("bonCommandeId") Long bonCommandeId,
                                      @Param("dateDebut") String dateDebut,
                                      @Param("dateFin") String dateFin,
                                      @Param("statut") String statut,
                                      @Param("orderBy") String orderBy,
                                      Pageable pageable);
}
