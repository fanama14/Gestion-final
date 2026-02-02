package com.gestion.repository;

import com.gestion.entity.BonCommandeClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BonCommandeClientRepository extends JpaRepository<BonCommandeClient, Long> {
    List<BonCommandeClient> findByFactureProformaId(Long factureProformaId);
    List<BonCommandeClient> findByStatut(Integer statut);
    List<BonCommandeClient> findAllByOrderByDateCreationDesc();
}