package com.gestion.service;

import com.gestion.entity.Caisse;
import com.gestion.entity.MouvementCaisse;
import com.gestion.repository.CaisseRepository;
import com.gestion.repository.MouvementCaisseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CaisseService {

    private final CaisseRepository caisseRepository;
    private final MouvementCaisseRepository mouvementCaisseRepository;

    public List<Caisse> findAll() {
        return caisseRepository.findAll();
    }

    public List<Caisse> findAllActives() {
        return caisseRepository.findByEstActifTrue();
    }

    public Optional<Caisse> findById(Long id) {
        return caisseRepository.findById(id);
    }

    public Caisse save(Caisse caisse) {
        if (caisse.getId() == null) {
            caisse.setDateCreation(LocalDate.now());
        }
        return caisseRepository.save(caisse);
    }

    public void delete(Long id) {
        caisseRepository.deleteById(id);
    }

    public BigDecimal getSolde(Long caisseId) {
        BigDecimal solde = mouvementCaisseRepository.getSoldeByCaisse(caisseId);
        return solde != null ? solde : BigDecimal.ZERO;
    }

    public List<MouvementCaisse> getMouvements(Long caisseId) {
        return mouvementCaisseRepository.findByCaisseId(caisseId);
    }
}
