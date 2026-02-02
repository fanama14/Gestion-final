package com.gestion.repository;

import com.gestion.entity.StatutCampagne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatutCampagneRepository extends JpaRepository<StatutCampagne, Long> {
    Optional<StatutCampagne> findByLibelle(String libelle);
}
