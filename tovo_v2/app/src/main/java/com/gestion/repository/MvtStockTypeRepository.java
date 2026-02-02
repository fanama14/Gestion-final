package com.gestion.repository;

import com.gestion.entity.MvtStockType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MvtStockTypeRepository extends JpaRepository<MvtStockType, Long> {
    Optional<MvtStockType> findByLibelle(String libelle);
}
