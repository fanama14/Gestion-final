package com.gestion.service;

import com.gestion.entity.Client;
import com.gestion.entity.FactureProforma;
import com.gestion.entity.FactureProformaFille;
import com.gestion.entity.Produit;
import com.gestion.entity.Utilisateur;
import com.gestion.repository.ClientRepository;
import com.gestion.repository.FactureProformaRepository;
import com.gestion.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DevisService {

    private final FactureProformaRepository factureProformaRepository;
    private final ClientRepository clientRepository;
    private final UtilisateurRepository utilisateurRepository;

    // Méthodes spécifiques aux devis
    public FactureProforma creerDevisBrouillon() {
        // Récupérer l'utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Récupérer le premier client disponible, ou créer un client par défaut
        Client client = clientRepository.findAll().stream().findFirst()
                .orElseGet(() -> {
                    Client defaultClient = Client.builder()
                            .nom("Client")
                            .prenom("Par Défaut")
                            .telephone("0000000000")
                            .build();
                    return clientRepository.save(defaultClient);
                });

        FactureProforma fp = FactureProforma.builder()
            .dateCreation(LocalDate.now())
            .client(client)
            .nomClient(client.getNom() + " " + client.getPrenom())
            .utilisateur(utilisateur)
            .build();
        fp.setStatut(com.gestion.entity.DevisStatut.BROUILLON);
        fp.setStatutDate(LocalDate.now());
        return fp;
    }

    public FactureProforma ajouterLigneDevis(Long devisId, Produit produit, Integer quantite, BigDecimal prixUnitaire) {
        Optional<FactureProforma> optional = findById(devisId);
        if (optional.isPresent()) {
            FactureProforma devis = optional.get();

            FactureProformaFille ligne = FactureProformaFille.builder()
                    .produit(produit)
                    .quantite(quantite)
                    .prixUnitaire(prixUnitaire)
                    .factureProforma(devis)
                    .build();

            devis.getLignes().add(ligne);
            return save(devis);
        }
        throw new RuntimeException("Devis non trouvé");
    }

    public FactureProforma calculerRemise(Long devisId, BigDecimal pourcentageRemise) {
        Optional<FactureProforma> optional = findById(devisId);
        if (optional.isPresent()) {
            FactureProforma devis = optional.get();
            BigDecimal montantTotal = devis.getMontantTotal();

            // Appliquer la remise sur chaque ligne
            for (FactureProformaFille ligne : devis.getLignes()) {
                BigDecimal prixOriginal = ligne.getPrixUnitaire();
                BigDecimal remise = prixOriginal.multiply(pourcentageRemise).divide(BigDecimal.valueOf(100));
                ligne.setPrixUnitaire(prixOriginal.subtract(remise));
            }

            return save(devis);
        }
        throw new RuntimeException("Devis non trouvé");
    }

    public List<FactureProforma> findDevisByStatut(String statut) {
        // Cette méthode nécessiterait d'ajouter un champ statut à FactureProforma
        // Pour l'instant, on retourne tous les devis
        return findAll();
    }

    // Méthodes de base héritées de FactureProformaService
    public List<FactureProforma> findAll() {
        return factureProformaRepository.findAllByOrderByDateCreationDesc();
    }

    public Optional<FactureProforma> findById(Long id) {
        return factureProformaRepository.findById(id);
    }

    public List<FactureProforma> findByClient(Long clientId) {
        return factureProformaRepository.findByClientId(clientId);
    }

    public FactureProforma save(FactureProforma facture) {
        if (facture.getId() == null) {
            facture.setDateCreation(LocalDate.now());
        }
        return factureProformaRepository.save(facture);
    }

    public void delete(Long id) {
        factureProformaRepository.deleteById(id);
    }

    public long count() {
        return factureProformaRepository.count();
    }
}