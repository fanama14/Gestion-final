package com.gestion.service;

import com.gestion.entity.Fournisseur;
import com.gestion.repository.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FournisseurService {

    private final FournisseurRepository fournisseurRepository;

    public List<Fournisseur> findAll() {
        return fournisseurRepository.findAll();
    }
    
    public Page<Fournisseur> findWithFilters(String libelle, Pageable pageable) {
        return fournisseurRepository.findWithFilters(libelle, pageable);
    }

    public Optional<Fournisseur> findById(Long id) {
        return fournisseurRepository.findById(id);
    }

    public Fournisseur save(Fournisseur fournisseur) {
        return fournisseurRepository.save(fournisseur);
    }

    public void delete(Long id) {
        fournisseurRepository.deleteById(id);
    }

    public long count() {
        return fournisseurRepository.count();
    }
}
