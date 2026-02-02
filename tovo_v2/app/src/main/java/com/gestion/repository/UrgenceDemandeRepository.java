package com.gestion.repository;

import com.gestion.entity.UrgenceDemande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UrgenceDemandeRepository extends JpaRepository<UrgenceDemande, Long> {
}
