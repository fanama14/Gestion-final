package com.gestion.service;

import com.gestion.entity.BonCommande;
import com.gestion.entity.DemandeAchat;
import com.gestion.entity.DemandeAchatHistorique;
import com.gestion.entity.Utilisateur;
import com.gestion.repository.DemandeAchatRepository;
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
public class DemandeAchatService {

    private final DemandeAchatRepository demandeAchatRepository;
    private final BonCommandeService bonCommandeService;

    public List<DemandeAchat> findAll() {
        return demandeAchatRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<DemandeAchat> findById(Long id) {
        return demandeAchatRepository.findById(id);
    }

    public Optional<DemandeAchat> findByIdWithLignes(Long id) {
        return demandeAchatRepository.findByIdWithLignes(id);
    }

    public List<DemandeAchat> findByStatut(Integer statut) {
        return demandeAchatRepository.findByStatut(statut);
    }

    public DemandeAchat save(DemandeAchat demandeAchat) {
        if (demandeAchat.getId() == null) {
            demandeAchat.setDateCreation(LocalDate.now());
            demandeAchat.setStatut(0); // Brouillon
        }
        
        // Associer les lignes à la demande parente (relation bidirectionnelle)
        if (demandeAchat.getLignes() != null) {
            demandeAchat.getLignes().forEach(ligne -> ligne.setDemandeAchat(demandeAchat));
        }
        
        return demandeAchatRepository.save(demandeAchat);
    }

    public DemandeAchat updateStatut(Long id, Integer nouveauStatut, Utilisateur utilisateur, String description) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        demande.setStatut(nouveauStatut);

        DemandeAchatHistorique historique = DemandeAchatHistorique.builder()
                .dateCreation(LocalDate.now())
                .statut(nouveauStatut)
                .description(description)
                .utilisateur(utilisateur)
                .demandeAchat(demande)
                .build();

        if (demande.getHistoriques() == null) {
            demande.setHistoriques(new ArrayList<>());
        }
        demande.getHistoriques().add(historique);

        return demandeAchatRepository.save(demande);
    }

    /**
     * Valide une demande d'achat (approuve ou rejette)
     * Vérifie que l'utilisateur n'est pas le créateur (séparation des tâches) SAUF pour les ADMIN
     * Si approuvée, crée automatiquement un Bon de Commande en brouillon
     */
    public DemandeAchat valider(Long id, Utilisateur validateur, boolean approuver, String commentaire) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        // Vérifier que la demande est en attente
        if (demande.getStatut() != 1) {
            throw new RuntimeException("Seules les demandes en attente peuvent être validées");
        }

        // Séparation des tâches : le créateur RESPONSABLE_ACHAT ne peut pas valider sa propre demande
        // SAUF si c'est un ADMIN
        if (demande.getUtilisateur().getId().equals(validateur.getId())) {
            boolean isAdmin = validateur.getUtilisateurRoles().stream()
                    .anyMatch(ur -> "ADMIN".equals(ur.getRole().getLibelle()));
            
            if (!isAdmin) {
                throw new RuntimeException("Vous ne pouvez pas valider votre propre demande d'achat");
            }
        }

        Integer nouveauStatut = approuver ? 2 : 3; // 2 = Validée, 3 = Rejetée
        String description = approuver ? "Approuvée" : "Rejetée";
        if (commentaire != null && !commentaire.isEmpty()) {
            description += " - " + commentaire;
        }

        DemandeAchat demandeValidee = updateStatut(id, nouveauStatut, validateur, description);

        // Si la demande est approuvée, créer automatiquement un Bon de Commande en brouillon
        if (approuver) {
            creerBonCommandeDepuisDemande(demandeValidee, validateur);
        }

        return demandeValidee;
    }

    /**
     * Crée automatiquement un Bon de Commande en brouillon à partir d'une demande validée
     */
    private void creerBonCommandeDepuisDemande(DemandeAchat demande, Utilisateur createur) {
        BonCommande bonCommande = BonCommande.builder()
                .dateCreation(LocalDate.now())
                .statut(0) // Brouillon - En attente de sélection du fournisseur
                .montant(BigDecimal.ZERO) // Sera calculé après sélection du fournisseur
                .demandeAchat(demande)
                .fournisseur(null) // À définir ultérieurement
                .utilisateur(createur)
                .build();

        bonCommandeService.save(bonCommande);
    }

    /**
     * Soumettre une demande pour validation (passe de Brouillon à En attente)
     */
    public DemandeAchat soumettre(Long id, Utilisateur utilisateur) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (demande.getStatut() != 0) {
            throw new RuntimeException("Seules les demandes en brouillon peuvent être soumises");
        }

        // Vérifier que la demande a au moins une ligne
        if (demande.getLignes() == null || demande.getLignes().isEmpty()) {
            throw new RuntimeException("La demande doit contenir au moins un article");
        }

        // Vérifier que la justification est présente
        if (demande.getDescription() == null || demande.getDescription().trim().isEmpty()) {
            throw new RuntimeException("Une justification est obligatoire");
        }

        return updateStatut(id, 1, utilisateur, "Soumise pour validation");
    }

    public void delete(Long id) {
        demandeAchatRepository.deleteById(id);
    }

    public long count() {
        return demandeAchatRepository.count();
    }

    public Page<DemandeAchat> findWithFilters(Long idMin, Long idMax, String description, Long demandeurId, String dateDebut, String dateFin, Integer statut, Long urgenceId, String orderBy, Pageable pageable) {
        return demandeAchatRepository.findWithFilters(idMin, idMax, description, demandeurId, dateDebut, dateFin, statut, urgenceId, orderBy, pageable);
    }

    public long countByStatut(Integer statut) {
        return demandeAchatRepository.findByStatut(statut).size();
    }
}
