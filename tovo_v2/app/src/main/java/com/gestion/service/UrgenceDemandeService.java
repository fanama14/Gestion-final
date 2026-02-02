package com.gestion.service;

import com.gestion.entity.UrgenceDemande;
import com.gestion.repository.UrgenceDemandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrgenceDemandeService {

    private final UrgenceDemandeRepository urgenceDemandeRepository;

    public List<UrgenceDemande> findAll() {
        return urgenceDemandeRepository.findAll();
    }

    public Optional<UrgenceDemande> findById(Long id) {
        return urgenceDemandeRepository.findById(id);
    }

    public UrgenceDemande save(UrgenceDemande urgence) {
        return urgenceDemandeRepository.save(urgence);
    }

    public void delete(Long id) {
        urgenceDemandeRepository.deleteById(id);
    }
}
