package com.gestion.controller;

import com.gestion.dto.CommandeClientDto;
import com.gestion.entity.BonCommandeClient;
import com.gestion.service.BonCommandeClientService;
import com.gestion.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/livraison")
@RequiredArgsConstructor
public class LivraisonController {

    private final BonCommandeClientService commandeService;
    private final PdfService pdfService;

    @GetMapping("/commandes-a-livrer")
    public ResponseEntity<List<CommandeClientDto>> getCommandesALivrer() {
        // Récupérer les commandes confirmées (statut = 1)
        List<BonCommandeClient> commandes = commandeService.findByStatut(1);
        List<CommandeClientDto> dtos = commandes.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/commande/{id}/preparer")
    public ResponseEntity<CommandeClientDto> preparerLivraison(@PathVariable Long id) {
        // TODO: Implémenter la logique de préparation de livraison
        // - Vérifier le stock disponible
        // - Réserver le stock si nécessaire
        // - Générer un bon de livraison

        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            // Pour l'instant, on marque juste la commande comme livrée
            BonCommandeClient livree = commandeService.livrerCommande(id);
            return ResponseEntity.ok(convertToDto(livree));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/commande/{id}/valider-sortie-stock")
    public ResponseEntity<CommandeClientDto> validerSortieStock(@PathVariable Long id) {
        try {
            Optional<BonCommandeClient> commande = commandeService.findById(id);
            if (commande.isPresent()) {
                // TODO: Récupérer l'utilisateur connecté depuis le contexte de sécurité
                // Pour l'instant, on utilise un ID par défaut (1L)
                Long utilisateurId = 1L;

                // Exécuter la sortie de stock en utilisant FIFO/FEFO
                commandeService.executerSortieStock(commande.get(), utilisateurId);

                return ResponseEntity.ok(convertToDto(commande.get()));
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/commande/{id}/bon-livraison")
    public ResponseEntity<byte[]> genererBonLivraison(@PathVariable Long id) {
        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            // byte[] pdfBytes = pdfService.generateBonLivraisonPdf(commande.get());

            // HttpHeaders headers = new HttpHeaders();
            // headers.setContentType(MediaType.APPLICATION_PDF);
            // headers.setContentDispositionFormData("attachment", "bon-livraison-" + id + ".pdf");
            // headers.setContentLength(pdfBytes.length);

            // return ResponseEntity.ok()
            //         .headers(headers)
            //         .body(pdfBytes);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/commande/{id}/signature")
    public ResponseEntity<CommandeClientDto> enregistrerSignature(@PathVariable Long id) {
        // TODO: Implémenter l'enregistrement de la signature de réception
        Optional<BonCommandeClient> commande = commandeService.findById(id);
        if (commande.isPresent()) {
            return ResponseEntity.ok(convertToDto(commande.get()));
        }
        return ResponseEntity.notFound().build();
    }

    private CommandeClientDto convertToDto(BonCommandeClient commande) {
        return CommandeClientDto.builder()
                .id(commande.getId())
                .dateCreation(commande.getDateCreation())
                .statut(commande.getStatut())
                .statutLibelle(commande.getStatutLibelle())
                .factureProformaId(commande.getFactureProforma() != null ? commande.getFactureProforma().getId() : null)
                .stockReserve(false) // À implémenter
                .stockDisponible(false) // À implémenter
                .build();
    }
}