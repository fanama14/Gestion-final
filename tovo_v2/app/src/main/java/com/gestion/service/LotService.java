package com.gestion.service;

import com.gestion.dto.*;
import com.gestion.entity.*;
import com.gestion.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LotService {

    private final LotRepository lotRepository;
    private final ProduitService produitService;
    private final UtilisateurService utilisateurService;
    private final StockRepository stockRepository;

    public List<Lot> findAll() {
        return lotRepository.findAll();
    }

    public Optional<Lot> findById(Long id) {
        return lotRepository.findById(id);
    }

    public Optional<Lot> findByCodeLot(String codeLot) {
        return lotRepository.findByCodeLot(codeLot);
    }

    public List<Lot> findByProduit(Long produitId) {
        return lotRepository.findByProduitId(produitId);
    }

    public List<Lot> findByProduitNonBloques(Long produitId) {
        return lotRepository.findByProduitIdAndEstBloqueFalse(produitId);
    }

    public List<Lot> findLotsBloques() {
        return lotRepository.findByEstBloqueTrue();
    }

    public List<Lot> findLotsExpires() {
        return lotRepository.findExpiredLots(LocalDate.now());
    }

    public List<Lot> findLotsProcheDlc(int joursAvant) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(joursAvant);
        return lotRepository.findLotsExpiringBetween(today, endDate);
    }

    public Lot save(Lot lot) {
        return lotRepository.save(lot);
    }

    public Lot creerLot(Long produitId, String codeLot, LocalDate dateReception, 
                        LocalDate dateDlc, LocalDate dateDluo, Long utilisateurId) {
        Produit produit = produitService.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouve"));
        
        Utilisateur utilisateur = null;
        if (utilisateurId != null) {
            utilisateur = utilisateurService.findById(utilisateurId).orElse(null);
        }

        Lot lot = Lot.builder()
                .codeLot(codeLot != null ? codeLot : genererCodeLot(produit))
                .produit(produit)
                .dateReception(dateReception != null ? dateReception : LocalDate.now())
                .dateDlc(dateDlc)
                .dateDluo(dateDluo)
                .estBloque(false)
                .utilisateur(utilisateur)
                .dateCreation(LocalDateTime.now())
                .build();

        return lotRepository.save(lot);
    }

    public String genererCodeLot(Produit produit) {
        String prefix = produit.getCode() != null ? produit.getCode().substring(0, Math.min(3, produit.getCode().length())) : "LOT";
        String datePart = LocalDate.now().toString().replace("-", "");
        long count = lotRepository.findByProduitId(produit.getId()).size() + 1;
        return String.format("%s-%s-%04d", prefix, datePart, count);
    }

    public Lot bloquerLot(Long lotId, String motif) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new RuntimeException("Lot non trouve"));
        
        lot.setEstBloque(true);
        lot.setMotifBlocage(motif);
        lot.setDateBlocage(LocalDate.now());
        
        return lotRepository.save(lot);
    }

    public Lot debloquerLot(Long lotId) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new RuntimeException("Lot non trouve"));
        
        lot.setEstBloque(false);
        lot.setMotifBlocage(null);
        lot.setDateBlocage(null);
        
        return lotRepository.save(lot);
    }

    public void bloquerLotsExpires() {
        List<Lot> lotsExpires = lotRepository.findExpiredLots(LocalDate.now());
        for (Lot lot : lotsExpires) {
            if (!lot.getEstBloque()) {
                lot.setEstBloque(true);
                lot.setMotifBlocage("Blocage automatique - DLC depassee");
                lot.setDateBlocage(LocalDate.now());
                lotRepository.save(lot);
            }
        }
    }

    public void delete(Long id) {
        lotRepository.deleteById(id);
    }

    public long count() {
        return lotRepository.count();
    }

    public long countBloques() {
        return lotRepository.countBloques();
    }

    public long countExpires() {
        return lotRepository.countExpires();
    }

    public List<Lot> findLotsActifs() {
        return lotRepository.findByEstBloqueFalse();
    }

    public List<Lot> findByCodeLotContaining(String codeLot) {
        return lotRepository.findByCodeLotContainingIgnoreCase(codeLot);
    }

    // Methodes FIFO/FEFO/LIFO
    public List<Lot> findByProduitOrderByFefo(Long produitId) {
        return lotRepository.findByProduitOrderByFefo(produitId);
    }

    public List<Lot> findByProduitOrderByFifo(Long produitId) {
        return lotRepository.findByProduitOrderByFifo(produitId);
    }

    public List<Lot> findByProduitOrderByLifo(Long produitId) {
        return lotRepository.findByProduitOrderByLifo(produitId);
    }

    public List<Lot> findByProduitSelonMethode(Long produitId, MethodeSortie methode) {
        switch (methode) {
            case FEFO:
                return findByProduitOrderByFefo(produitId);
            case LIFO:
                return findByProduitOrderByLifo(produitId);
            case FIFO:
            default:
                return findByProduitOrderByFifo(produitId);
        }
    }

    // Conversion DTO
    public LotDto toDto(Lot lot) {
        Integer quantiteTotale = 0;
        if (lot.getStocks() != null) {
            quantiteTotale = lot.getStocks().stream()
                    .mapToInt(s -> s.getQuantite() != null ? s.getQuantite() : 0)
                    .sum();
        }

        int joursAvantExpiration = 0;
        if (lot.getDateDlc() != null) {
            joursAvantExpiration = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), lot.getDateDlc());
        }

        return LotDto.builder()
                .id(lot.getId())
                .codeLot(lot.getCodeLot())
                .numeroLotFournisseur(lot.getNumeroLotFournisseur())
                .dateReception(lot.getDateReception())
                .dateDlc(lot.getDateDlc())
                .dateDluo(lot.getDateDluo())
                .dateFabrication(lot.getDateFabrication())
                .origine(lot.getOrigine())
                .certificat(lot.getCertificat())
                .estBloque(lot.getEstBloque())
                .motifBlocage(lot.getMotifBlocage())
                .dateBlocage(lot.getDateBlocage())
                .notes(lot.getNotes())
                .dateCreation(lot.getDateCreation())
                .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                .produitCode(lot.getProduit() != null ? lot.getProduit().getCode() : null)
                .produitLibelle(lot.getProduit() != null ? lot.getProduit().getLibelle() : null)
                .fournisseurId(lot.getFournisseur() != null ? lot.getFournisseur().getId() : null)
                .fournisseurNom(lot.getFournisseur() != null ? lot.getFournisseur().getLibelle() : null)
                .utilisateurId(lot.getUtilisateur() != null ? lot.getUtilisateur().getId() : null)
                .utilisateurNom(lot.getUtilisateur() != null ? lot.getUtilisateur().getNom() : null)
                .quantiteTotale(quantiteTotale)
                .expire(lot.isExpire())
                .procheDlc(lot.isProcheDlc(30))
                .joursAvantExpiration(joursAvantExpiration)
                .build();
    }

    public List<LotDto> toDtoList(List<Lot> lots) {
        return lots.stream().map(this::toDto).collect(Collectors.toList());
    }
}
