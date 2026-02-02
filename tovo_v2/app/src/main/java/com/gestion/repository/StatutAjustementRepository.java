package com.gestion.repository;

import com.gestion.entity.StatutAjustement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatutAjustementRepository extends JpaRepository<StatutAjustement, Long> {
    Optional<StatutAjustement> findByLibelle(String libelle);
}
