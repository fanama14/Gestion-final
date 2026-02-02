package com.gestion.service;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmplacementService {

    private final EmplacementRepository emplacementRepository;
    private final DepotRepository depotRepository;
    private final StockRepository stockRepository;

    public List<Emplacement> findAll() {
        return emplacementRepository.findAll();
    }

    public List<Emplacement> findActifs() {
        return emplacementRepository.findByEstActifTrue();
    }

    public Optional<Emplacement> findById(Long id) {
        return emplacementRepository.findById(id);
    }

    public Optional<Emplacement> findByCode(String code) {
        return emplacementRepository.findByCode(code);
    }

    public List<Emplacement> findByDepot(Long depotId) {
        return emplacementRepository.findByDepotId(depotId);
    }

    public List<Emplacement> findByDepotActifs(Long depotId) {
        return emplacementRepository.findByDepotIdAndEstActifTrue(depotId);
    }

    public List<Emplacement> findBySite(Long siteId) {
        return emplacementRepository.findBySiteId(siteId);
    }

    public List<Emplacement> findByType(String type) {
        return emplacementRepository.findByTypeEmplacement(type);
    }

    public List<Emplacement> findByDepotAndType(Long depotId, String type) {
        return emplacementRepository.findByDepotIdAndType(depotId, type);
    }

    public Emplacement save(Emplacement emplacement) {
        return emplacementRepository.save(emplacement);
    }

    public Emplacement creerEmplacement(Long depotId, String code, String libelle, 
                                         String typeEmplacement, Integer capaciteMax,
                                         String allee, String rangee, String niveau) {
        Depot depot = depotRepository.findById(depotId)
                .orElseThrow(() -> new RuntimeException("Depot non trouve"));

        Emplacement emplacement = Emplacement.builder()
                .depot(depot)
                .code(code)
                .libelle(libelle)
                .typeEmplacement(typeEmplacement != null ? typeEmplacement : "STOCKAGE")
                .capaciteMax(capaciteMax)
                .allee(allee)
                .rangee(rangee)
                .niveau(niveau)
                .estActif(true)
                .build();

        return emplacementRepository.save(emplacement);
    }

    public void delete(Long id) {
        emplacementRepository.deleteById(id);
    }

    public long count() {
        return emplacementRepository.count();
    }

    public long countByDepot(Long depotId) {
        return emplacementRepository.countByDepotId(depotId);
    }

    public long countActifsByDepot(Long depotId) {
        return emplacementRepository.countActifsByDepotId(depotId);
    }

    public Integer getQuantiteStockByEmplacement(Long emplacementId) {
        List<Stock> stocks = stockRepository.findByEmplacementId(emplacementId);
        return stocks.stream()
                .mapToInt(s -> s.getQuantite() != null ? s.getQuantite() : 0)
                .sum();
    }

    // Conversion DTO
    public EmplacementDto toDto(Emplacement emplacement) {
        Integer quantiteStock = getQuantiteStockByEmplacement(emplacement.getId());
        Integer tauxOccupation = null;
        if (emplacement.getCapaciteMax() != null && emplacement.getCapaciteMax() > 0) {
            tauxOccupation = (quantiteStock * 100) / emplacement.getCapaciteMax();
        }

        return EmplacementDto.builder()
                .id(emplacement.getId())
                .code(emplacement.getCode())
                .libelle(emplacement.getLibelle())
                .typeEmplacement(emplacement.getTypeEmplacement())
                .capaciteMax(emplacement.getCapaciteMax())
                .estActif(emplacement.getEstActif())
                .allee(emplacement.getAllee())
                .rangee(emplacement.getRangee())
                .niveau(emplacement.getNiveau())
                .codeComplet(emplacement.getCodeComplet())
                .depotId(emplacement.getDepot() != null ? emplacement.getDepot().getId() : null)
                .depotNom(emplacement.getDepot() != null ? emplacement.getDepot().getNom() : null)
                .siteLibelle(emplacement.getDepot() != null && emplacement.getDepot().getSite() != null ? 
                        emplacement.getDepot().getSite().getLibelle() : null)
                .quantiteStock(quantiteStock)
                .tauxOccupation(tauxOccupation)
                .build();
    }

    public List<EmplacementDto> toDtoList(List<Emplacement> emplacements) {
        return emplacements.stream().map(this::toDto).collect(Collectors.toList());
    }
}
