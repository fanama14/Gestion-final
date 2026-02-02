package com.gestion.repository;

import com.gestion.entity.FournisseurArticlePrix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FournisseurArticlePrixRepository extends JpaRepository<FournisseurArticlePrix, Long> {
    
    List<FournisseurArticlePrix> findByFournisseurId(Long fournisseurId);
    
    List<FournisseurArticlePrix> findByArticleId(Long articleId);
    
    @Query("SELECT p FROM FournisseurArticlePrix p WHERE p.article.id = :articleId AND p.fournisseur.id = :fournisseurId AND p.estActif = true ORDER BY p.dateCreation DESC")
    List<FournisseurArticlePrix> findPrixActifs(@Param("articleId") Long articleId, @Param("fournisseurId") Long fournisseurId);
    
    @Query("SELECT COUNT(p) > 0 FROM FournisseurArticlePrix p WHERE p.article.id = :articleId AND p.fournisseur.id = :fournisseurId AND p.estActif = true")
    boolean hasPrixActif(@Param("articleId") Long articleId, @Param("fournisseurId") Long fournisseurId);
    
    List<FournisseurArticlePrix> findByEstActifTrue();
}
