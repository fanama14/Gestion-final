package com.gestion.repository;

import com.gestion.entity.FactureProforma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FactureProformaRepository extends JpaRepository<FactureProforma, Long> {
    List<FactureProforma> findByClientId(Long clientId);
    List<FactureProforma> findAllByOrderByDateCreationDesc();
}
