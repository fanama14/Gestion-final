package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EcartInventaireService {

    private final EcartInventaireRepository ecartRepository;
    private final StatutEcartRepository statutEcartRepository;

    public List<EcartInventaire> findAll() {
        return ecartRepository.findAll();
    }

    public List<EcartInventaire> findByCampagneId(Long campagneId) {
        return ecartRepository.findByCampagneId(campagneId);
    }

    public List<EcartInventaire> findByCampagneIdWithEcart(Long campagneId) {
        return ecartRepository.findByCampagneIdWithEcart(campagneId);
    }

    public Optional<EcartInventaire> findById(Long id) {
        return ecartRepository.findById(id);
    }

    public List<EcartInventaire> findByStatut(String statutLibelle) {
        return ecartRepository.findByStatutLibelle(statutLibelle);
    }

    public List<EcartInventaire> findEcartsNonResolus() {
        return ecartRepository.findAll().stream()
                .filter(e -> !"RÉSOLU".equals(e.getStatut().getLibelle()))
                .toList();
    }

    @Transactional
    public EcartInventaire justifierEcart(Long ecartId, String justification) {
        EcartInventaire ecart = ecartRepository.findById(ecartId)
                .orElseThrow(() -> new RuntimeException("Écart non trouvé"));

        StatutEcart statutJustifie = statutEcartRepository.findByLibelle("JUSTIFIÉ")
                .orElseThrow(() -> new RuntimeException("Statut JUSTIFIÉ non trouvé"));

        ecart.setJustification(justification);
        ecart.setStatut(statutJustifie);

        return ecartRepository.save(ecart);
    }

    @Transactional
    public EcartInventaire resoudreEcart(Long ecartId) {
        EcartInventaire ecart = ecartRepository.findById(ecartId)
                .orElseThrow(() -> new RuntimeException("Écart non trouvé"));

        StatutEcart statutResolu = statutEcartRepository.findByLibelle("RÉSOLU")
                .orElseThrow(() -> new RuntimeException("Statut RÉSOLU non trouvé"));

        ecart.setStatut(statutResolu);

        return ecartRepository.save(ecart);
    }
}
