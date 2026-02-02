package com.gestion.repository;

import com.gestion.entity.StatutEcart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatutEcartRepository extends JpaRepository<StatutEcart, Long> {
    Optional<StatutEcart> findByLibelle(String libelle);
}
