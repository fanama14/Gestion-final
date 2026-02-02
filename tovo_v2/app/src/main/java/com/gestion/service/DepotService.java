package com.gestion.service;

import com.gestion.dto.DepotDto;
import com.gestion.entity.Depot;
import com.gestion.entity.Site;
import com.gestion.entity.Stock;
import com.gestion.repository.DepotRepository;
import com.gestion.repository.EmplacementRepository;
import com.gestion.repository.SiteRepository;
import com.gestion.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DepotService {

    private final DepotRepository depotRepository;
    private final SiteRepository siteRepository;
    private final EmplacementRepository emplacementRepository;
    private final StockRepository stockRepository;

    public List<Depot> findAll() {
        return depotRepository.findAll();
    }

    public List<Depot> findActifs() {
        return depotRepository.findByEstActifTrue();
    }

    public Optional<Depot> findById(Long id) {
        return depotRepository.findById(id);
    }

    public Optional<Depot> findByCode(String code) {
        return depotRepository.findByCode(code);
    }

    public List<Depot> findBySite(Long siteId) {
        return depotRepository.findBySiteId(siteId);
    }

    public List<Depot> findBySiteActifs(Long siteId) {
        return depotRepository.findBySiteIdAndEstActifTrue(siteId);
    }

    public Optional<Depot> findPrincipal() {
        return depotRepository.findByEstPrincipalTrue();
    }

    public Depot save(Depot depot) {
        return depotRepository.save(depot);
    }

    public Depot creerDepot(Long siteId, String code, String nom, String adresse, Boolean estPrincipal) {
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new RuntimeException("Site non trouve"));

        Depot depot = Depot.builder()
                .site(site)
                .code(code)
                .nom(nom)
                .adresse(adresse)
                .estActif(true)
                .estPrincipal(estPrincipal != null ? estPrincipal : false)
                .build();

        return depotRepository.save(depot);
    }

    public void delete(Long id) {
        depotRepository.deleteById(id);
    }

    public long count() {
        return depotRepository.count();
    }

    public long countActifs() {
        return depotRepository.countActifs();
    }

    public Integer getQuantiteTotaleStock(Long depotId) {
        List<Stock> stocks = stockRepository.findByDepotId(depotId);
        return stocks.stream()
                .mapToInt(s -> s.getQuantite() != null ? s.getQuantite() : 0)
                .sum();
    }

    // Conversion DTO
    public DepotDto toDto(Depot depot) {
        return DepotDto.builder()
                .id(depot.getId())
                .code(depot.getCode())
                .nom(depot.getNom())
                .adresse(depot.getAdresse())
                .estActif(depot.getEstActif())
                .estPrincipal(depot.getEstPrincipal())
                .siteId(depot.getSite() != null ? depot.getSite().getId() : null)
                .siteLibelle(depot.getSite() != null ? depot.getSite().getLibelle() : null)
                .nombreEmplacements(emplacementRepository.countByDepotId(depot.getId()))
                .emplacementsActifs(emplacementRepository.countActifsByDepotId(depot.getId()))
                .quantiteTotaleStock(getQuantiteTotaleStock(depot.getId()))
                .build();
    }

    public List<DepotDto> toDtoList(List<Depot> depots) {
        return depots.stream().map(this::toDto).collect(Collectors.toList());
    }
}
