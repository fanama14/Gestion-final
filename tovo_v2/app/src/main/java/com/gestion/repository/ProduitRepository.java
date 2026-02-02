package com.gestion.repository;

import com.gestion.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    Optional<Produit> findByCode(String code);
    Optional<Produit> findByLibelle(String libelle);
    List<Produit> findByEstActifTrue();
    
    @Query("SELECT p FROM Produit p WHERE p.libelle LIKE %:search% OR p.code LIKE %:search%")
    List<Produit> searchByLibelleOrCode(String search);
}
