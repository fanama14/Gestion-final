package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.FactureFournisseurRepository;
import com.gestion.repository.MouvementCaisseRepository;
import com.gestion.repository.TypeMouvementCaisseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FactureFournisseurService {

    private final FactureFournisseurRepository factureFournisseurRepository;
    private final BonReceptionService bonReceptionService;
    private final MouvementCaisseRepository mouvementCaisseRepository;
    private final TypeMouvementCaisseRepository typeMouvementCaisseRepository;

    public List<FactureFournisseur> findAll() {
        return factureFournisseurRepository.findAll();
    }

    public Optional<FactureFournisseur> findById(Long id) {
        return factureFournisseurRepository.findById(id);
    }

    public List<FactureFournisseur> findByBonCommande(Long bonCommandeId) {
        return factureFournisseurRepository.findByBonCommandeId(bonCommandeId);
    }

    public List<FactureFournisseur> findByEstValide(Boolean estValide) {
        return factureFournisseurRepository.findByEstValide(estValide);
    }

    public FactureFournisseur save(FactureFournisseur facture) {
        if (facture.getId() == null) {
            facture.setDateCreation(LocalDate.now());
            facture.setEstValide(null); // Null = en attente de validation
        }
        return factureFournisseurRepository.save(facture);
    }

    /**
     * Valide une facture fournisseur en effectuant le 3-Way Match
     * (Bon de Commande = Réception = Facture)
     */
    public ValidationResult validerFacture3WayMatch(Long factureId) {
        FactureFournisseur facture = factureFournisseurRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        if (facture.getEstValide() != null) {
            throw new RuntimeException("Cette facture a déjà été validée");
        }

        ValidationResult result = new ValidationResult();
        BonCommande commande = facture.getBonCommande();

        // 1. Vérifier qu'il existe une réception pour ce bon de commande
        List<BonReception> receptions = bonReceptionService.findByBonCommande(commande.getId());
        if (receptions.isEmpty()) {
            result.setValide(false);
            result.getProblemes().add("Aucune réception trouvée pour ce bon de commande");
            facture.setEstValide(false);
            factureFournisseurRepository.save(facture);
            return result;
        }

        // 2. Vérifier que toutes les réceptions sont validées
        boolean toutesValidees = receptions.stream()
                .allMatch(r -> "Validé".equals(r.getStatut()));
        
        if (!toutesValidees) {
            result.setValide(false);
            result.getProblemes().add("Certaines réceptions ne sont pas encore validées");
            facture.setEstValide(false);
            factureFournisseurRepository.save(facture);
            return result;
        }

        // 3. Comparer montant facture vs montant bon de commande (tolérance 2%)
        BigDecimal montantCommande = commande.getMontant();
        BigDecimal montantFacture = facture.getMontant();
        
        BigDecimal tolerance = montantCommande.multiply(new BigDecimal("0.02"));
        BigDecimal ecart = montantFacture.subtract(montantCommande).abs();

        if (ecart.compareTo(tolerance) > 0) {
            result.setValide(false);
            result.getProblemes().add(String.format(
                    "Écart de montant trop important: BC=%.2f, Facture=%.2f, Écart=%.2f (>2%%)",
                    montantCommande, montantFacture, ecart));
            facture.setEstValide(false);
            factureFournisseurRepository.save(facture);
            return result;
        }

        // 4. Vérifier les écarts de quantité dans les réceptions
        // NE PAS rejeter automatiquement, juste collecter les écarts pour information
        for (BonReception reception : receptions) {
            List<com.gestion.dto.EcartDto> ecartsDtos = bonReceptionService.verifierEcarts(reception.getId());
            if (!ecartsDtos.isEmpty()) {
                // Ajouter comme avertissement, pas comme erreur bloquante
                result.setNecessiteDecision(true);
                for (com.gestion.dto.EcartDto ecartDto : ecartsDtos) {
                    result.getEcartsReception().add(String.format("BR-%d: %s - Commandé: %d, Reçu: %d (Écart: %d)",
                        reception.getId(), ecartDto.getArticleLibelle(), 
                        ecartDto.getQuantiteCommandee(), ecartDto.getQuantiteRecue(), ecartDto.getEcart()));
                }
            }
        }

        // Si tout est OK sans écarts
        if (result.isValide() && !result.isNecessiteDecision()) {
            facture.setEstValide(true);
            result.setMessage("Facture conforme - 3-Way Match validé");
            factureFournisseurRepository.save(facture);
        } else if (result.isNecessiteDecision()) {
            // Des écarts ont été détectés, laisser l'utilisateur décider
            result.setMessage("Écarts détectés - Vérifiez l'historique et décidez");
            // Ne pas sauvegarder estValide, reste null pour permettre la décision
        } else {
            // Autres problèmes bloquants (pas de réception, montant incorrect, etc.)
            facture.setEstValide(false);
            result.setMessage("Facture non conforme - Voir les problèmes détectés");
            factureFournisseurRepository.save(facture);
        }

        return result;
    }

    public void delete(Long id) {
        factureFournisseurRepository.deleteById(id);
    }

    public long count() {
        return factureFournisseurRepository.count();
    }

    public long countEnAttente() {
        return factureFournisseurRepository.findAll().stream()
                .filter(f -> f.getEstValide() == null)
                .count();
    }

    public long countConformes() {
        return factureFournisseurRepository.findByEstValide(true).size();
    }

    public long countEnLitige() {
        return factureFournisseurRepository.findByEstValide(false).size();
    }

    /**
     * Effectue le paiement d'une facture validée
     * Crée automatiquement un mouvement de caisse (Décaissement)
     * Le paiement n'est possible que si la facture est validée (estValide = true)
     */
    public MouvementCaisse payerFacture(Long factureId, Caisse caisse, Utilisateur utilisateur) {
        FactureFournisseur facture = factureFournisseurRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        // Vérifier que la facture est validée (3-Way Match OK)
        if (facture.getEstValide() == null) {
            throw new RuntimeException("La facture n'a pas encore été validée");
        }
        if (!facture.getEstValide()) {
            throw new RuntimeException("La facture n'est pas conforme - Paiement impossible");
        }

        // Vérifier que la facture n'a pas déjà été payée
        if (facture.getMouvementCaisse() != null) {
            throw new RuntimeException("Cette facture a déjà été payée");
        }

        // Récupérer le type de mouvement "Décaissement" (ID = 2)
        TypeMouvementCaisse typeDecaissement = typeMouvementCaisseRepository.findById(2L)
                .orElseThrow(() -> new RuntimeException("Type de mouvement 'Décaissement' non trouvé"));

        // Créer le mouvement de caisse pour le paiement
        MouvementCaisse mouvement = MouvementCaisse.builder()
                .montant(facture.getMontant())
                .dateCreation(LocalDate.now())
                .typeMouvementCaisse(typeDecaissement)
                .caisse(caisse)
                .build();

        MouvementCaisse mouvementSauvegarde = mouvementCaisseRepository.save(mouvement);

        // Lier le mouvement à la facture
        facture.setMouvementCaisse(mouvementSauvegarde);
        factureFournisseurRepository.save(facture);

        return mouvementSauvegarde;
    }

    /**
     * Vérifie si une facture peut être payée
     */
    public boolean peutEtrePayee(Long factureId) {
        return factureFournisseurRepository.findById(factureId)
                .map(f -> Boolean.TRUE.equals(f.getEstValide()) && f.getMouvementCaisse() == null)
                .orElse(false);
    }

    /**
     * Signale un litige sur une facture avec écarts
     */
    @Transactional
    public void signalerLitige(Long factureId, String motif) {
        FactureFournisseur facture = factureFournisseurRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));
        
        if (facture.getEstValide() != null) {
            throw new RuntimeException("Cette facture a déjà été traitée");
        }
        
        facture.setEstValide(false);
        // TODO: Ajouter le motif dans une table d'historique si nécessaire
        factureFournisseurRepository.save(facture);
    }

    /**
     * Accepte une facture malgré les écarts détectés
     */
    @Transactional
    public void accepterMalgreEcarts(Long factureId, String justification) {
        FactureFournisseur facture = factureFournisseurRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));
        
        if (facture.getEstValide() != null) {
            throw new RuntimeException("Cette facture a déjà été traitée");
        }
        
        facture.setEstValide(true);
        // TODO: Ajouter la justification dans une table d'historique si nécessaire
        factureFournisseurRepository.save(facture);
    }

    /**
     * Classe pour le résultat de validation
     */
    public static class ValidationResult {
        private boolean valide = true;
        private String message;
        private List<String> problemes = new ArrayList<>();
        private List<String> ecartsReception = new ArrayList<>();
        private boolean necessiteDecision = false;

        public boolean isValide() {
            return valide && problemes.isEmpty();
        }

        public void setValide(boolean valide) {
            this.valide = valide;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public List<String> getProblemes() {
            return problemes;
        }

        public void setProblemes(List<String> problemes) {
            this.problemes = problemes;
        }

        public List<String> getEcartsReception() {
            return ecartsReception;
        }

        public void setEcartsReception(List<String> ecartsReception) {
            this.ecartsReception = ecartsReception;
        }

        public boolean isNecessiteDecision() {
            return necessiteDecision;
        }

        public void setNecessiteDecision(boolean necessiteDecision) {
            this.necessiteDecision = necessiteDecision;
        }
    }
}
