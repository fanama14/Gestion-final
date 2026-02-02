package com.gestion.repository;

import com.gestion.entity.FacturePayement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FacturePayementRepository extends JpaRepository<FacturePayement, Long> {
    List<FacturePayement> findByFactureProformaId(Long factureProformaId);
    List<FacturePayement> findByStatut(Integer statut);
    List<FacturePayement> findAllByOrderByDateCreationDesc();
}