package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CampagneInventaireService {

    private final CampagneInventaireRepository campagneRepository;
    private final StatutCampagneRepository statutCampagneRepository;
    private final ComptageInventaireRepository comptageRepository;
    private final StockRepository stockRepository;
    private final DepotRepository depotRepository;
    private final ProduitRepository produitRepository;
    private final EmplacementStockRepository emplacementStockRepository;

    public List<CampagneInventaire> findAll() {
        return campagneRepository.findAllByOrderByDateCreationDesc();
    }
    
    public Page<CampagneInventaire> searchByCriteria(Long id, String description, 
            LocalDate dateDebut, LocalDate dateFin, Long statutId, Long depotId, 
            Long createurId, Pageable pageable) {
        
        // Récupérer toutes les campagnes
        List<CampagneInventaire> allCampagnes = campagneRepository.findAll();
        
        // Appliquer les filtres en Java
        List<CampagneInventaire> filteredCampagnes = allCampagnes.stream()
            .filter(c -> id == null || c.getId().equals(id))
            .filter(c -> description == null || description.isEmpty() || 
                    c.getDescription().toLowerCase().contains(description.toLowerCase()))
            .filter(c -> dateDebut == null || !c.getDateDebut().isBefore(dateDebut))
            .filter(c -> dateFin == null || c.getDateFin() == null || !c.getDateFin().isAfter(dateFin))
            .filter(c -> statutId == null || c.getStatut().getId().equals(statutId))
            .filter(c -> depotId == null || c.getDepots().stream().anyMatch(d -> d.getId().equals(depotId)))
            .filter(c -> createurId == null || c.getUtilisateur().getId().equals(createurId))
            .collect(Collectors.toList());
        
        // Appliquer le tri (par ID)
        if (pageable.getSort().isSorted()) {
            filteredCampagnes.sort((c1, c2) -> {
                if (pageable.getSort().getOrderFor("id").isDescending()) {
                    return c2.getId().compareTo(c1.getId());
                } else {
                    return c1.getId().compareTo(c2.getId());
                }
            });
        }
        
        // Pagination manuelle
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredCampagnes.size());
        List<CampagneInventaire> paginatedList = start < filteredCampagnes.size() ? 
            filteredCampagnes.subList(start, end) : new ArrayList<>();
        
        return new PageImpl<>(paginatedList, pageable, filteredCampagnes.size());
    }

    public Optional<CampagneInventaire> findById(Long id) {
        return campagneRepository.findById(id);
    }

    public List<CampagneInventaire> findByStatut(String statutLibelle) {
        return campagneRepository.findByStatutLibelle(statutLibelle);
    }

    public List<CampagneInventaire> findCampagnesOuvertes() {
        return campagneRepository.findByStatutLibelle("OUVERT");
    }

    public boolean isDepotBloque(Long depotId) {
        return campagneRepository.existsCampagneOuverteForDepot(depotId);
    }

    @Transactional
    public CampagneInventaire creerCampagne(CampagneInventaire campagne, List<Long> depotIds, List<Long> produitIds, Utilisateur utilisateur) {
        // Vérifier qu'aucun dépôt ciblé n'a déjà une campagne ouverte
        for (Long depotId : depotIds) {
            if (isDepotBloque(depotId)) {
                throw new IllegalStateException("Le dépôt ID " + depotId + " a déjà une campagne ouverte");
            }
        }

        StatutCampagne statutOuvert = statutCampagneRepository.findByLibelle("OUVERT")
                .orElseThrow(() -> new RuntimeException("Statut OUVERT non trouvé"));

        campagne.setStatut(statutOuvert);
        campagne.setDateCreation(LocalDate.now());
        campagne.setDateDebut(LocalDate.now());
        campagne.setUtilisateur(utilisateur);

        // Ajouter les dépôts
        List<Depot> depots = depotRepository.findAllById(depotIds);
        campagne.setDepots(depots);

        // Ajouter les produits (si vide = tous les produits)
        if (produitIds != null && !produitIds.isEmpty()) {
            List<Produit> produits = produitRepository.findAllById(produitIds);
            campagne.setProduits(produits);
        }

        CampagneInventaire savedCampagne = campagneRepository.save(campagne);

        // Créer les comptages pour chaque stock concerné
        initialiserComptages(savedCampagne, utilisateur);

        return savedCampagne;
    }

    private void initialiserComptages(CampagneInventaire campagne, Utilisateur utilisateur) {
        List<Long> depotIds = campagne.getDepots().stream().map(Depot::getId).toList();
        List<Long> produitIds = campagne.getProduits().stream().map(Produit::getId).toList();

        // Récupérer tous les stocks concernés
        List<Stock> stocksCandidats;
        if (produitIds.isEmpty()) {
            // Tous les produits
            stocksCandidats = stockRepository.findAll();
        } else {
            // Seulement les produits sélectionnés
            stocksCandidats = produitIds.stream()
                    .flatMap(produitId -> stockRepository.findByProduitId(produitId).stream())
                    .collect(Collectors.toList());
        }

        // Pour chaque stock, récupérer le dernier emplacement et vérifier les conditions
        for (Stock stock : stocksCandidats) {
            // Filtre 1 : quantité > 0
            if (stock.getQuantite() == null || stock.getQuantite() <= 0) {
                continue;
            }
            
            // Filtre 2 : vérifier le dépôt via le dernier emplacement_stock
            Optional<EmplacementStock> dernierEmplacement = emplacementStockRepository.findLatestByStockId(stock.getId());
            
            if (dernierEmplacement.isEmpty()) {
                // Pas d'emplacement pour ce stock
                continue;
            }
            
            Long idDepotEmplacement = dernierEmplacement.get().getEmplacement().getDepot().getId();
            if (!depotIds.contains(idDepotEmplacement)) {
                // Le dépôt ne correspond pas
                continue;
            }

            // Créer le comptage avec la quantité du stock
            ComptageInventaire comptage = ComptageInventaire.builder()
                    .campagne(campagne)
                    .stock(stock)
                    .quantiteSysteme(stock.getQuantite())
                    .utilisateur(utilisateur)
                    .dateSaisie(null) // Sera rempli lors de la saisie
                    .build();
            comptageRepository.save(comptage);
        }
    }

    @Transactional
    public CampagneInventaire fermerCampagne(Long id) {
        CampagneInventaire campagne = campagneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campagne non trouvée"));

        if (!"OUVERT".equals(campagne.getStatut().getLibelle())) {
            throw new IllegalStateException("La campagne n'est pas ouverte");
        }

        StatutCampagne statutFerme = statutCampagneRepository.findByLibelle("FERME")
                .orElseThrow(() -> new RuntimeException("Statut FERME non trouvé"));

        campagne.setStatut(statutFerme);
        campagne.setDateFin(LocalDate.now());

        return campagneRepository.save(campagne);
    }

    @Transactional
    public CampagneInventaire annulerCampagne(Long id) {
        CampagneInventaire campagne = campagneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campagne non trouvée"));

        StatutCampagne statutAnnule = statutCampagneRepository.findByLibelle("ANNULE")
                .orElseThrow(() -> new RuntimeException("Statut ANNULE non trouvé"));

        campagne.setStatut(statutAnnule);
        campagne.setDateFin(LocalDate.now());

        return campagneRepository.save(campagne);
    }

    public long countComptages(CampagneInventaire campagne) {
        return comptageRepository.countByCampagne(campagne);
    }

    public long countComptagesEffectues(CampagneInventaire campagne) {
        return comptageRepository.countByCampagneAndQuantiteReelleIsNotNull(campagne);
    }
}
