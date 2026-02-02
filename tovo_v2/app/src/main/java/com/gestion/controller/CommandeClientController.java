package com.gestion.controller;

import com.gestion.dto.CommandeClientDto;
import com.gestion.entity.BonCommandeClient;
import com.gestion.entity.FactureProforma;
import com.gestion.service.BonCommandeClientService;
import com.gestion.service.DevisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/commandes-client")
@RequiredArgsConstructor
public class CommandeClientController {

    private final BonCommandeClientService commandeService;
    private final DevisService devisService;

    @GetMapping
    public ResponseEntity<List<CommandeClientDto>> getAllCommandes() {
        List<BonCommandeClient> commandes = commandeService.findAll();
        List<CommandeClientDto> dtos = commandes.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommandeClientDto> getCommandeById(@PathVariable Long id) {
        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            return ResponseEntity.ok(convertToDto(commande.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/from-devis/{devisId}")
    public ResponseEntity<CommandeClientDto> createCommandeFromDevis(@PathVariable Long devisId) {
        Optional<FactureProforma> devis = devisService.findById(devisId);
        if (devis.isPresent()) {
            BonCommandeClient commande = commandeService.createFromDevis(devis.get());
            return ResponseEntity.ok(convertToDto(commande));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/confirmer")
    public ResponseEntity<CommandeClientDto> confirmerCommande(@PathVariable Long id) {
        BonCommandeClient commande = commandeService.confirmerCommande(id);
        return ResponseEntity.ok(convertToDto(commande));
    }

    @PostMapping("/{id}/livrer")
    public ResponseEntity<CommandeClientDto> livrerCommande(@PathVariable Long id) {
        BonCommandeClient commande = commandeService.livrerCommande(id);
        return ResponseEntity.ok(convertToDto(commande));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommandeClientDto> updateCommande(@PathVariable Long id, @RequestBody CommandeClientDto dto) {
        Optional<BonCommandeClient> existing = commandeService.findById(id);
        if (existing.isPresent()) {
            BonCommandeClient commande = existing.get();
            commande.setStatut(dto.getStatut());
            BonCommandeClient saved = commandeService.save(commande);
            return ResponseEntity.ok(convertToDto(saved));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCommande(@PathVariable Long id) {
        commandeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private CommandeClientDto convertToDto(BonCommandeClient commande) {
        // Vérifier si la commande a des réservations actives
        boolean stockReserve = commandeService.hasReservationsActives(commande.getId());
        
        // Vérifier si le stock est disponible pour la commande
        boolean stockDisponible = false;
        if (commande.getFactureProforma() != null) {
            stockDisponible = commandeService.verifierDisponibiliteStock(commande.getFactureProforma());
        }
        
        return CommandeClientDto.builder()
                .id(commande.getId())
                .dateCreation(commande.getDateCreation())
                .statut(commande.getStatut())
                .statutLibelle(commande.getStatutLibelle())
                .factureProformaId(commande.getFactureProforma() != null ? commande.getFactureProforma().getId() : null)
                .stockReserve(stockReserve)
                .stockDisponible(stockDisponible)
                .build();
    }
}