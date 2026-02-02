package com.gestion.repository;

import com.gestion.entity.FactureFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactureFournisseurRepository extends JpaRepository<FactureFournisseur, Long> {
    List<FactureFournisseur> findByBonCommandeId(Long bonCommandeId);
    List<FactureFournisseur> findByEstValide(Boolean estValide);
}
