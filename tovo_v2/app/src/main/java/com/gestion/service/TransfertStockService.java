package com.gestion.service;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TransfertStockService {

    private final TransfertStockRepository transfertStockRepository;
    private final StockRepository stockRepository;
    private final EmplacementRepository emplacementRepository;
    private final MvtStockRepository mvtStockRepository;
    private final MvtStockTypeRepository mvtStockTypeRepository;
    private final UtilisateurService utilisateurService;

    public List<TransfertStock> findAll() {
        return transfertStockRepository.findAllByOrderByDateTransfertDesc();
    }

    public Optional<TransfertStock> findById(Long id) {
        return transfertStockRepository.findById(id);
    }

    public Optional<TransfertStock> findByReference(String reference) {
        return transfertStockRepository.findByReference(reference);
    }

    public List<TransfertStock> findByStatut(String statut) {
        return transfertStockRepository.findByStatut(statut);
    }

    public List<TransfertStock> findByStock(Long stockId) {
        return transfertStockRepository.findByStockId(stockId);
    }

    public List<TransfertStock> findByEmplacement(Long emplacementId) {
        return transfertStockRepository.findByEmplacement(emplacementId);
    }

    public List<TransfertStock> findByDepot(Long depotId) {
        return transfertStockRepository.findByDepot(depotId);
    }

    public TransfertStock save(TransfertStock transfert) {
        return transfertStockRepository.save(transfert);
    }

    /**
     * Creer et executer un transfert de stock entre emplacements
     */
    public TransfertStock creerTransfert(Long stockId, Long emplacementSourceId, 
                                          Long emplacementDestinationId, Integer quantite, 
                                          String motif, Long utilisateurId) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock non trouve"));

        if (stock.getQuantiteDisponible() < quantite) {
            throw new RuntimeException("Quantite insuffisante. Disponible: " + stock.getQuantiteDisponible());
        }

        Emplacement source = emplacementRepository.findById(emplacementSourceId)
                .orElseThrow(() -> new RuntimeException("Emplacement source non trouve"));

        Emplacement destination = emplacementRepository.findById(emplacementDestinationId)
                .orElseThrow(() -> new RuntimeException("Emplacement destination non trouve"));

        Utilisateur utilisateur = utilisateurService.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouve"));

        // Creer le transfert
        TransfertStock transfert = TransfertStock.builder()
                .reference(genererReference())
                .stock(stock)
                .emplacementSource(source)
                .emplacementDestination(destination)
                .quantite(quantite)
                .motif(motif)
                .statut("EN_COURS")
                .utilisateur(utilisateur)
                .dateTransfert(LocalDateTime.now())
                .build();

        return transfertStockRepository.save(transfert);
    }

    /**
     * Valider un transfert - Met à jour les quantités de stock
     */
    public TransfertStock validerTransfert(Long transfertId) {
        TransfertStock transfert = transfertStockRepository.findById(transfertId)
                .orElseThrow(() -> new RuntimeException("Transfert non trouve"));

        if (!"EN_COURS".equals(transfert.getStatut()) && !"EN_ATTENTE".equals(transfert.getStatut())) {
            throw new RuntimeException("Seuls les transferts en attente ou en cours peuvent etre valides");
        }

        Stock stockSource = transfert.getStock();
        Integer quantiteTransfert = transfert.getQuantite();

        // Vérifier que la quantité est toujours disponible
        if (stockSource.getQuantiteDisponible() < quantiteTransfert) {
            throw new RuntimeException("Quantite insuffisante. Disponible: " + stockSource.getQuantiteDisponible());
        }

        // Type de mouvement transfert
        MvtStockType typeTransfert = mvtStockTypeRepository.findByLibelle("Transfert")
                .orElseGet(() -> {
                    MvtStockType type = new MvtStockType();
                    type.setLibelle("Transfert");
                    return mvtStockTypeRepository.save(type);
                });

        // === MISE A JOUR DES QUANTITES ===
        
        // 1. Diminuer la quantité du stock source
        stockSource.setQuantite(stockSource.getQuantite() - quantiteTransfert);
        stockSource.calculerValeurStock();
        stockRepository.save(stockSource);

        // 2. Chercher ou créer un stock dans l'emplacement destination
        Stock stockDestination = findOrCreateStockDestination(stockSource, transfert.getEmplacementDestination(), quantiteTransfert);

        // Creer mouvement de sortie
        MvtStock mvtSortie = MvtStock.builder()
                .reference(genererReferenceMvt("TRF-S"))
                .quantite(-quantiteTransfert)
                .mvtStockType(typeTransfert)
                .stock(stockSource)
                .utilisateur(transfert.getUtilisateur())
                .emplacementSource(transfert.getEmplacementSource())
                .motif("Transfert sortie: " + transfert.getReference())
                .build();
        mvtSortie = mvtStockRepository.save(mvtSortie);

        // Creer mouvement d'entree
        MvtStock mvtEntree = MvtStock.builder()
                .reference(genererReferenceMvt("TRF-E"))
                .quantite(quantiteTransfert)
                .mvtStockType(typeTransfert)
                .stock(stockDestination)
                .utilisateur(transfert.getUtilisateur())
                .emplacementDestination(transfert.getEmplacementDestination())
                .motif("Transfert entree: " + transfert.getReference())
                .build();
        mvtEntree = mvtStockRepository.save(mvtEntree);

        // Mettre a jour le transfert
        transfert.setMvtStockSortie(mvtSortie);
        transfert.setMvtStockEntree(mvtEntree);
        transfert.setStatut("TERMINE");

        return transfertStockRepository.save(transfert);
    }

    /**
     * Trouve ou crée un stock dans l'emplacement destination
     */
    private Stock findOrCreateStockDestination(Stock stockSource, Emplacement destination, Integer quantite) {
        // Chercher un stock existant avec le même produit et lot dans la destination
        List<Stock> stocksExistants = stockRepository.findByProduitId(stockSource.getProduit().getId());
        
        for (Stock s : stocksExistants) {
            if (s.getEmplacement() != null && 
                s.getEmplacement().getId().equals(destination.getId()) &&
                ((s.getCodeLot() == null && stockSource.getCodeLot() == null) ||
                 (s.getCodeLot() != null && s.getCodeLot().equals(stockSource.getCodeLot())))) {
                // Stock existant trouvé - augmenter sa quantité
                s.setQuantite(s.getQuantite() + quantite);
                s.calculerValeurStock();
                return stockRepository.save(s);
            }
        }

        // Créer un nouveau stock dans la destination
        Stock newStock = Stock.builder()
                .produit(stockSource.getProduit())
                .lot(stockSource.getLot())
                .codeLot(stockSource.getCodeLot())
                .emplacement(destination)
                .quantite(quantite)
                .quantiteReservee(0)
                .prixUnitaire(stockSource.getPrixUnitaire())
                .dateDlc(stockSource.getDateDlc())
                .dateDluo(stockSource.getDateDluo())
                .statut("DISPONIBLE")
                .build();
        
        return stockRepository.save(newStock);
    }

    /**
     * Annuler un transfert
     */
    public TransfertStock annulerTransfert(Long transfertId) {
        TransfertStock transfert = transfertStockRepository.findById(transfertId)
                .orElseThrow(() -> new RuntimeException("Transfert non trouve"));

        if (!"EN_COURS".equals(transfert.getStatut())) {
            throw new RuntimeException("Seuls les transferts en cours peuvent etre annules");
        }

        transfert.setStatut("ANNULE");
        return transfertStockRepository.save(transfert);
    }

    public String genererReference() {
        return "TRF-" + java.time.LocalDate.now().toString().replace("-", "") + "-" + 
               UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public String genererReferenceMvt(String prefix) {
        return prefix + "-" + java.time.LocalDate.now().toString().replace("-", "") + "-" + 
               UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public void delete(Long id) {
        TransfertStock transfert = transfertStockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transfert non trouve"));
        
        if ("EN_COURS".equals(transfert.getStatut())) {
            annulerTransfert(id);
        }
        transfertStockRepository.deleteById(id);
    }

    public long count() {
        return transfertStockRepository.count();
    }

    public long countByStatut(String statut) {
        return transfertStockRepository.countByStatut(statut);
    }

    // Conversion DTO
    public TransfertStockDto toDto(TransfertStock transfert) {
        return TransfertStockDto.builder()
                .id(transfert.getId())
                .reference(transfert.getReference())
                .quantite(transfert.getQuantite())
                .dateTransfert(transfert.getDateTransfert())
                .motif(transfert.getMotif())
                .statut(transfert.getStatut())
                .stockId(transfert.getStock() != null ? transfert.getStock().getId() : null)
                .stockCodeLot(transfert.getStock() != null ? transfert.getStock().getCodeLot() : null)
                .produitLibelle(transfert.getStock() != null && transfert.getStock().getProduit() != null ? 
                        transfert.getStock().getProduit().getLibelle() : null)
                .emplacementSourceId(transfert.getEmplacementSource() != null ? transfert.getEmplacementSource().getId() : null)
                .emplacementSourceCode(transfert.getEmplacementSource() != null ? transfert.getEmplacementSource().getCode() : null)
                .depotSourceNom(transfert.getEmplacementSource() != null && transfert.getEmplacementSource().getDepot() != null ? 
                        transfert.getEmplacementSource().getDepot().getNom() : null)
                .emplacementDestinationId(transfert.getEmplacementDestination() != null ? transfert.getEmplacementDestination().getId() : null)
                .emplacementDestinationCode(transfert.getEmplacementDestination() != null ? transfert.getEmplacementDestination().getCode() : null)
                .depotDestinationNom(transfert.getEmplacementDestination() != null && transfert.getEmplacementDestination().getDepot() != null ? 
                        transfert.getEmplacementDestination().getDepot().getNom() : null)
                .utilisateurId(transfert.getUtilisateur() != null ? transfert.getUtilisateur().getId() : null)
                .utilisateurNom(transfert.getUtilisateur() != null ? transfert.getUtilisateur().getNom() : null)
                .build();
    }

    public List<TransfertStockDto> toDtoList(List<TransfertStock> transferts) {
        return transferts.stream().map(this::toDto).collect(Collectors.toList());
    }
}
