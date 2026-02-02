package com.gestion.repository;

import com.gestion.entity.DemandeAchat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DemandeAchatRepository extends JpaRepository<DemandeAchat, Long> {
    List<DemandeAchat> findByStatut(Integer statut);
    List<DemandeAchat> findByUtilisateurId(Long utilisateurId);
    List<DemandeAchat> findAllByOrderByDateCreationDesc();
    
    @Query("SELECT DISTINCT d FROM DemandeAchat d " +
           "LEFT JOIN FETCH d.lignes l " +
           "LEFT JOIN FETCH l.article " +
           "WHERE d.id = :id")
    Optional<DemandeAchat> findByIdWithLignes(@Param("id") Long id);

    @Query(value = "SELECT * FROM demande_achat d WHERE " +
           "(:idMin IS NULL OR d.id_demande_achat >= :idMin) AND " +
           "(:idMax IS NULL OR d.id_demande_achat <= :idMax) AND " +
           "(:description IS NULL OR LOWER(d.description) LIKE LOWER('%' || :description || '%')) AND " +
           "(:demandeurId IS NULL OR d.id_utilisateur = :demandeurId) AND " +
           "(:dateDebut IS NULL OR d.date_creation >= TO_DATE(:dateDebut, 'YYYY-MM-DD')) AND " +
           "(:dateFin IS NULL OR d.date_creation <= TO_DATE(:dateFin, 'YYYY-MM-DD')) AND " +
           "(:statut IS NULL OR d.statut = :statut) AND " +
           "(:urgenceId IS NULL OR d.id_urgence = :urgenceId) " +
           "ORDER BY " +
           "CASE WHEN :orderBy = 'id_asc' THEN d.id_demande_achat END ASC, " +
           "CASE WHEN :orderBy = 'id_desc' THEN d.id_demande_achat END DESC, " +
           "CASE WHEN :orderBy IS NULL OR :orderBy = 'date_desc' THEN d.date_creation END DESC, " +
           "CASE WHEN :orderBy = 'date_asc' THEN d.date_creation END ASC", 
           countQuery = "SELECT COUNT(*) FROM demande_achat d WHERE " +
           "(:idMin IS NULL OR d.id_demande_achat >= :idMin) AND " +
           "(:idMax IS NULL OR d.id_demande_achat <= :idMax) AND " +
           "(:description IS NULL OR LOWER(d.description) LIKE LOWER('%' || :description || '%')) AND " +
           "(:demandeurId IS NULL OR d.id_utilisateur = :demandeurId) AND " +
           "(:dateDebut IS NULL OR d.date_creation >= TO_DATE(:dateDebut, 'YYYY-MM-DD')) AND " +
           "(:dateFin IS NULL OR d.date_creation <= TO_DATE(:dateFin, 'YYYY-MM-DD')) AND " +
           "(:statut IS NULL OR d.statut = :statut) AND " +
           "(:urgenceId IS NULL OR d.id_urgence = :urgenceId)",
           nativeQuery = true)
    Page<DemandeAchat> findWithFilters(@Param("idMin") Long idMin,
                                      @Param("idMax") Long idMax,
                                      @Param("description") String description,
                                      @Param("demandeurId") Long demandeurId,
                                      @Param("dateDebut") String dateDebut,
                                      @Param("dateFin") String dateFin,
                                      @Param("statut") Integer statut,
                                      @Param("urgenceId") Long urgenceId,
                                      @Param("orderBy") String orderBy,
                                      Pageable pageable);
}
