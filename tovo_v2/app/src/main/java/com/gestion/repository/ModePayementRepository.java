package com.gestion.repository;

import com.gestion.entity.ModePayement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModePayementRepository extends JpaRepository<ModePayement, Long> {
}
