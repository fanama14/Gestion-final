package com.gestion.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataInitializationService {

    private final DataGeneratorService dataGeneratorService;

    @Transactional
    public void initializeAllData() {
        log.info("========================================");
        log.info("DÉBUT DE LA GÉNÉRATION DES DONNÉES");
        log.info("========================================");

        long startTime = System.currentTimeMillis();

        try {
            // Étape 1: Entités de base (sans FK)
            dataGeneratorService.generateFournisseurs(8);
            dataGeneratorService.generateArticles(15);
            dataGeneratorService.generateClients(20);
            
            // Étape 2: Produits (FK vers Unite)
            dataGeneratorService.generateProduits(20);
            
            // Étape 3: Stocks (FK vers Produit)
            dataGeneratorService.generateStocks(40);
            
            // Étape 4: Emplacements Stock (FK vers Stock, Emplacement, Utilisateur)
            dataGeneratorService.generateEmplacementStocks(80);
            
            // Étape 5: Mouvements de stock (FK vers Stock, MvtStockType, Utilisateur)
            dataGeneratorService.generateMouvementsStock(100);
            
            // Étape 6: Demandes d'achat (FK vers Utilisateur)
            dataGeneratorService.generateDemandesAchat(25);
            
            // Étape 7: Bons de commande (FK vers DemandeAchat, Fournisseur, Utilisateur)
            dataGeneratorService.generateBonsCommande(30);
            
            // Étape 8: Bons de réception (FK vers BonCommande, Utilisateur)
            dataGeneratorService.generateBonsReception(25);
            
            // Étape 9: Factures proforma (FK vers Client, Utilisateur)
            dataGeneratorService.generateFacturesProforma(35);
            
            // Étape 10: Mouvements caisse (FK vers Caisse, TypeMouvementCaisse)
            dataGeneratorService.generateMouvementsCaisse(50);

            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;

            log.info("========================================");
            log.info("✅ GÉNÉRATION TERMINÉE AVEC SUCCÈS");
            log.info("Durée: {} secondes", duration);
            log.info("Total: ~448 enregistrements générés");
            log.info("========================================");

        } catch (Exception e) {
            log.error("❌ ERREUR LORS DE LA GÉNÉRATION DES DONNÉES", e);
            throw e;
        }
    }

    @Transactional
    public void generateSpecificTable(String tableName, int count) {
        log.info("Génération spécifique: {} (count={})", tableName, count);

        switch (tableName.toLowerCase()) {
            case "fournisseurs":
                dataGeneratorService.generateFournisseurs(count);
                break;
            case "articles":
                dataGeneratorService.generateArticles(count);
                break;
            case "clients":
                dataGeneratorService.generateClients(count);
                break;
            case "produits":
                dataGeneratorService.generateProduits(count);
                break;
            case "stocks":
                dataGeneratorService.generateStocks(count);
                break;
            case "emplacement_stock":
            case "emplacements_stock":
                dataGeneratorService.generateEmplacementStocks(count);
                break;
            case "mouvements_stock":
                dataGeneratorService.generateMouvementsStock(count);
                break;
            case "demandes_achat":
                dataGeneratorService.generateDemandesAchat(count);
                break;
            case "bons_commande":
                dataGeneratorService.generateBonsCommande(count);
                break;
            case "bons_reception":
                dataGeneratorService.generateBonsReception(count);
                break;
            case "factures_proforma":
                dataGeneratorService.generateFacturesProforma(count);
                break;
            case "mouvements_caisse":
                dataGeneratorService.generateMouvementsCaisse(count);
                break;
            default:
                log.error("Table '{}' non reconnue", tableName);
                throw new IllegalArgumentException("Table non supportée: " + tableName);
        }

        log.info("✓ Génération de '{}' terminée", tableName);
    }
}
