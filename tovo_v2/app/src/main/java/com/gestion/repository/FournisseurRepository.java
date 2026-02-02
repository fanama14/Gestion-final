package com.gestion.repository;

import com.gestion.entity.Fournisseur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    
    @Query(value = "SELECT * FROM fournisseur WHERE " +
           "(:libelle IS NULL OR LOWER(libelle) LIKE LOWER(CONCAT('%', :libelle, '%'))) " +
           "ORDER BY id_fournisseur DESC",
           countQuery = "SELECT COUNT(*) FROM fournisseur WHERE " +
           "(:libelle IS NULL OR LOWER(libelle) LIKE LOWER(CONCAT('%', :libelle, '%')))",
           nativeQuery = true)
    Page<Fournisseur> findWithFilters(@Param("libelle") String libelle, Pageable pageable);
}
