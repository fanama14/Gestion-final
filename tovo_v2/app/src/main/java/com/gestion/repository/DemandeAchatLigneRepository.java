package com.gestion.repository;

import com.gestion.entity.DemandeAchatLigne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DemandeAchatLigneRepository extends JpaRepository<DemandeAchatLigne, Long> {
    
    List<DemandeAchatLigne> findByDemandeAchatId(Long demandeAchatId);
    
    void deleteByDemandeAchatId(Long demandeAchatId);
}
