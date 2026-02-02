package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.BonCommandeRepository;
import com.gestion.repository.DemandeAchatRepository;
import com.gestion.repository.FournisseurArticlePrixRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class BonCommandeService {

    private final BonCommandeRepository bonCommandeRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final FournisseurArticlePrixRepository prixRepository;

    public List<BonCommande> findAll() {
        return bonCommandeRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<BonCommande> findById(Long id) {
        return bonCommandeRepository.findById(id);
    }

    public List<BonCommande> findByStatut(Integer statut) {
        return bonCommandeRepository.findByStatut(statut);
    }

    public List<BonCommande> findByFournisseur(Long fournisseurId) {
        return bonCommandeRepository.findByFournisseurId(fournisseurId);
    }

    public BonCommande save(BonCommande bonCommande) {
        if (bonCommande.getId() == null) {
            bonCommande.setDateCreation(LocalDate.now());
            bonCommande.setStatut(0); // Brouillon
        }
        
        // Calculer automatiquement le montant si un fournisseur est sélectionné et qu'il y a une demande d'achat
        // ET que le montant n'est pas déjà défini
        if (bonCommande.getFournisseur() != null && bonCommande.getDemandeAchat() != null) {
            if (bonCommande.getMontant() == null || bonCommande.getMontant().signum() == 0) {
                BigDecimal montantCalcule = calculerMontantTotal(
                    bonCommande.getDemandeAchat().getId(),
                    bonCommande.getFournisseur().getId()
                );
                bonCommande.setMontant(montantCalcule);
            }
        }
        
        return bonCommandeRepository.save(bonCommande);
    }

    public BonCommande updateStatut(Long id, Integer nouveauStatut, Utilisateur utilisateur) {
        BonCommande commande = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        commande.setStatut(nouveauStatut);

        BonCommandeHistorique historique = BonCommandeHistorique.builder()
                .dateCreation(LocalDate.now())
                .statut(nouveauStatut)
                .utilisateur(utilisateur)
                .bonCommande(commande)
                .build();

        if (commande.getHistoriques() == null) {
            commande.setHistoriques(new ArrayList<>());
        }
        commande.getHistoriques().add(historique);

        return bonCommandeRepository.save(commande);
    }

    /**
     * Valide un bon de commande
     * Vérifie que le créateur n'est pas le validateur (séparation des tâches) SAUF pour les ADMIN
     */
    public BonCommande valider(Long id, Utilisateur validateur) {
        BonCommande commande = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        // Vérifier que le BC est en attente de validation
        if (commande.getStatut() != 1) {
            throw new RuntimeException("Seuls les bons de commande en attente peuvent être validés");
        }

        // Séparation des tâches : le créateur ne peut pas valider son propre BC
        // SAUF si c'est un ADMIN
        if (commande.getUtilisateur().getId().equals(validateur.getId())) {
            boolean isAdmin = validateur.getUtilisateurRoles().stream()
                    .anyMatch(ur -> "ADMIN".equals(ur.getRole().getLibelle()));

            if (!isAdmin) {
                throw new RuntimeException("Vous ne pouvez pas valider votre propre bon de commande");
            }
        }

        // Passer au statut 2 = Validé
        BonCommande validated = updateStatut(id, 2, validateur);

        return validated;
    }

    /**
     * Rejette un bon de commande
     */
    public BonCommande rejeter(Long id, Utilisateur validateur) {
        BonCommande commande = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        if (commande.getStatut() != 1) {
            throw new RuntimeException("Seuls les bons de commande en attente peuvent être rejetés");
        }

        // Passer au statut 3 = Rejeté
        return updateStatut(id, 3, validateur);
    }

    /**
     * Soumet un bon de commande pour validation
     */
    public BonCommande soumettre(Long id, Utilisateur utilisateur) {
        BonCommande commande = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        if (commande.getStatut() != 0) {
            throw new RuntimeException("Seuls les bons de commande en brouillon peuvent être soumis");
        }

        // Vérifier qu'un fournisseur est sélectionné
        if (commande.getFournisseur() == null) {
            throw new RuntimeException("Un fournisseur doit être sélectionné");
        }

        // Vérifier que le montant est renseigné
        if (commande.getMontant() == null || commande.getMontant().signum() <= 0) {
            throw new RuntimeException("Le montant doit être supérieur à 0");
        }

        // Passer au statut 1 = En attente de validation
        return updateStatut(id, 1, utilisateur);
    }

    public void delete(Long id) {
        bonCommandeRepository.deleteById(id);
    }

    public long count() {
        return bonCommandeRepository.count();
    }

    public Page<BonCommande> findWithFilters(Long fournisseurId, String dateDebut, String dateFin, Integer statut, String orderBy, Pageable pageable) {
        return bonCommandeRepository.findWithFilters(fournisseurId, dateDebut, dateFin, statut, orderBy, pageable);
    }

    /**
     * Calcule le montant total d'une demande pour un fournisseur donné
     * Vérifie que le fournisseur a des prix pour TOUS les articles de la demande
     * Sans utiliser le lazy loading (évite les LazyInitializationException)
     */
    public BigDecimal calculerMontantTotal(Long demandeId, Long fournisseurId) {
        DemandeAchat demande = demandeAchatRepository.findByIdWithLignes(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande d'achat non trouvée"));
        
        if (demande.getLignes() == null || demande.getLignes().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        // Vérifier que le fournisseur a des prix pour TOUS les articles
        for (DemandeAchatLigne ligne : demande.getLignes()) {
            if (ligne.getQuantite() != null && ligne.getQuantite() > 0) {
                if (!prixRepository.hasPrixActif(ligne.getArticle().getId(), fournisseurId)) {
                    // Fournisseur incomplet - ne peut pas fournir tous les articles
                    return BigDecimal.ZERO;
                }
            }
        }
        
        BigDecimal total = BigDecimal.ZERO;
        
        for (DemandeAchatLigne ligne : demande.getLignes()) {
            if (ligne.getQuantite() != null && ligne.getQuantite() > 0) {
                // Récupérer le prix actif le plus récent pour cet article et ce fournisseur
                List<FournisseurArticlePrix> prixList = prixRepository.findPrixActifs(
                    ligne.getArticle().getId(), 
                    fournisseurId
                );
                
                if (!prixList.isEmpty()) {
                    // Prendre le prix le plus récent (premier de la liste triée DESC)
                    FournisseurArticlePrix prix = prixList.get(0);
                    BigDecimal prixUnitaire = prix.getMontant();
                    BigDecimal montantLigne = prixUnitaire.multiply(new BigDecimal(ligne.getQuantite()));
                    total = total.add(montantLigne);
                }
            }
        }
        
        return total;
    }

    /**
     * Trouve le fournisseur avec le prix total le plus bas pour une demande d'achat
     * Ne considère que les fournisseurs qui peuvent fournir TOUS les articles
     * @return Map contenant le fournisseur recommandé et son prix total, ou null si aucun fournisseur complet
     */
    public java.util.Map<String, Object> getMeilleurFournisseur(Long demandeId, List<Fournisseur> fournisseurs) {
        if (fournisseurs == null || fournisseurs.isEmpty()) {
            return null;
        }

        Fournisseur meilleurFournisseur = null;
        BigDecimal meilleurPrix = null;
        int nbFournisseursComplets = 0;

        for (Fournisseur fournisseur : fournisseurs) {
            BigDecimal prixTotal = calculerMontantTotal(demandeId, fournisseur.getId());
            
            // Le calcul retourne 0 si le fournisseur est incomplet ou n'a pas de prix
            if (prixTotal.compareTo(BigDecimal.ZERO) > 0) {
                nbFournisseursComplets++;
                if (meilleurPrix == null || prixTotal.compareTo(meilleurPrix) < 0) {
                    meilleurPrix = prixTotal;
                    meilleurFournisseur = fournisseur;
                }
            }
        }

        if (meilleurFournisseur == null) {
            // Aucun fournisseur ne peut fournir tous les articles
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("error", nbFournisseursComplets == 0 ? 
                "Aucun fournisseur n'a de prix pour tous les articles demandés" : 
                "Erreur lors du calcul des prix");
            return result;
        }

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("fournisseur", meilleurFournisseur);
        result.put("montant", meilleurPrix);
        result.put("nbFournisseursComplets", nbFournisseursComplets);
        return result;
    }

    /**
     * Vérifie si un fournisseur peut fournir TOUS les articles de la demande d'achat
     * @return Map avec les infos : {"complet": true/false, "articlesManquants": [...]}
     */
    public java.util.Map<String, Object> verifierFournisseurComplet(Long demandeId, Long fournisseurId) {
        DemandeAchat demande = demandeAchatRepository.findByIdWithLignes(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande d'achat non trouvée"));
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        List<String> articlesManquants = new ArrayList<>();
        
        if (demande.getLignes() == null || demande.getLignes().isEmpty()) {
            result.put("complet", true);
            result.put("articlesManquants", articlesManquants);
            return result;
        }
        
        // Vérifier chaque article
        for (DemandeAchatLigne ligne : demande.getLignes()) {
            if (ligne.getQuantite() != null && ligne.getQuantite() > 0) {
                if (!prixRepository.hasPrixActif(ligne.getArticle().getId(), fournisseurId)) {
                    articlesManquants.add(ligne.getArticle().getLibelle());
                }
            }
        }
        
        boolean estComplet = articlesManquants.isEmpty();
        result.put("complet", estComplet);
        result.put("articlesManquants", articlesManquants);
        result.put("nombreArticlesManquants", articlesManquants.size());
        
        return result;
    }
}
