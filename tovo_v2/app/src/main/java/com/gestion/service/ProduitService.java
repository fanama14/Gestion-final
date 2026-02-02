package com.gestion.service;

import com.gestion.entity.Article;
import com.gestion.entity.Produit;
import com.gestion.repository.ProduitRepository;
import com.gestion.repository.UniteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final UniteRepository uniteRepository;

    public List<Produit> findAll() {
        return produitRepository.findAll();
    }

    public List<Produit> findAllActifs() {
        return produitRepository.findByEstActifTrue();
    }

    public Optional<Produit> findById(Long id) {
        return produitRepository.findById(id);
    }

    public Optional<Produit> findByCode(String code) {
        return produitRepository.findByCode(code);
    }

    public Optional<Produit> findByLibelle(String libelle) {
        return produitRepository.findByLibelle(libelle);
    }

    public List<Produit> search(String search) {
        return produitRepository.searchByLibelleOrCode(search);
    }

    public Produit save(Produit produit) {
        return produitRepository.save(produit);
    }

    public void delete(Long id) {
        produitRepository.deleteById(id);
    }

    public long count() {
        return produitRepository.count();
    }

    /**
     * Trouve ou crée un Produit à partir d'un Article
     * Recherche par libellé de l'article
     */
    public Produit findOrCreateFromArticle(Article article) {
        if (article == null) {
            throw new RuntimeException("Article est null");
        }

        // Chercher un produit existant avec le même libellé que l'article
        Optional<Produit> existingProduit = produitRepository.findByLibelle(article.getLibelle());
        
        if (existingProduit.isPresent()) {
            return existingProduit.get();
        }

        // Créer un nouveau produit
        // Récupérer une unité par défaut (la première disponible)
        var unite = uniteRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aucune unité disponible. Créez au moins une unité."));

        Produit nouveauProduit = Produit.builder()
                .code("ART-" + article.getId())
                .libelle(article.getLibelle())
                .estActif(true)
                .unite(unite)
                .build();

        return produitRepository.save(nouveauProduit);
    }
}
