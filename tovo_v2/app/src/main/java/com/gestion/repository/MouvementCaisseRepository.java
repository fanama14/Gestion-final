package com.gestion.repository;

import com.gestion.entity.MouvementCaisse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MouvementCaisseRepository extends JpaRepository<MouvementCaisse, Long> {
    List<MouvementCaisse> findByCaisseId(Long caisseId);
    
    @Query("SELECT SUM(m.montant) FROM MouvementCaisse m WHERE m.caisse.id = :caisseId")
    BigDecimal getSoldeByCaisse(Long caisseId);
}
