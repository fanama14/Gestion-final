package com.gestion.service;

import com.gestion.entity.FactureProforma;
import com.gestion.repository.FactureProformaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FactureProformaService {

    private final FactureProformaRepository factureProformaRepository;

    public List<FactureProforma> findAll() {
        return factureProformaRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<FactureProforma> findById(Long id) {
        return factureProformaRepository.findById(id);
    }

    public List<FactureProforma> findByClient(Long clientId) {
        return factureProformaRepository.findByClientId(clientId);
    }

    public FactureProforma save(FactureProforma facture) {
        if (facture.getId() == null) {
            facture.setDateCreation(LocalDate.now());
        }
        return factureProformaRepository.save(facture);
    }

    public void delete(Long id) {
        factureProformaRepository.deleteById(id);
    }

    public long count() {
        return factureProformaRepository.count();
    }
    
}
