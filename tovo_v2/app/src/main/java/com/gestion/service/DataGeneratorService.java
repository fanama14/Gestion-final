package com.gestion.service;

import com.gestion.entity.*;
import com.gestion.repository.*;
import com.github.javafaker.Faker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DataGeneratorService {

    private final Faker faker = new Faker(new Locale("fr"));
    private final Random random = new Random();

    // Repositories
    private final FournisseurRepository fournisseurRepository;
    private final ArticleRepository articleRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final StockRepository stockRepository;
    private final MvtStockRepository mvtStockRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final BonCommandeRepository bonCommandeRepository;
    private final BonReceptionRepository bonReceptionRepository;
    private final FactureProformaRepository factureProformaRepository;
    private final MouvementCaisseRepository mouvementCaisseRepository;
    private final UniteRepository uniteRepository;
    private final MvtStockTypeRepository mvtStockTypeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmplacementRepository emplacementRepository;
    private final EmplacementStockRepository emplacementStockRepository;
    private final CaisseRepository caisseRepository;
    private final TypeMouvementCaisseRepository typeMouvementCaisseRepository;
    private final ModePayementRepository modePayementRepository;

    // ========================================================================
    // FOURNISSEURS
    // ========================================================================
    public void generateFournisseurs(int count) {
        log.info("Génération de {} fournisseurs...", count);
        for (int i = 0; i < count; i++) {
            Fournisseur fournisseur = Fournisseur.builder()
                    .libelle(faker.company().name())
                    .build();
            fournisseurRepository.save(fournisseur);
        }
        log.info("✓ {} fournisseurs créés", count);
    }

    // ========================================================================
    // ARTICLES
    // ========================================================================
    public void generateArticles(int count) {
        log.info("Génération de {} articles...", count);
        for (int i = 0; i < count; i++) {
            Article article = Article.builder()
                    .libelle(faker.commerce().productName())
                    .build();
            articleRepository.save(article);
        }
        log.info("✓ {} articles créés", count);
    }

    // ========================================================================
    // CLIENTS
    // ========================================================================
    public void generateClients(int count) {
        log.info("Génération de {} clients...", count);
        for (int i = 0; i < count; i++) {
            String firstName = faker.name().firstName();
            String lastName = faker.name().lastName();
            Client client = Client.builder()
                    .nom(lastName)
                    .prenom(firstName)
                    .telephone(faker.phoneNumber().phoneNumber())
                    .build();
            clientRepository.save(client);
        }
        log.info("✓ {} clients créés", count);
    }

    // ========================================================================
    // PRODUITS
    // ========================================================================
    public void generateProduits(int count) {
        log.info("Génération de {} produits...", count);
        List<Unite> unites = uniteRepository.findAll();
        if (unites.isEmpty()) {
            log.error("Aucune unité trouvée. Veuillez charger data-reel.sql");
            return;
        }

        Set<String> usedCodes = new HashSet<>();
        for (int i = 0; i < count; i++) {
            String code;
            do {
                code = "P-" + String.format("%03d", i + 1);
            } while (usedCodes.contains(code));
            usedCodes.add(code);

            Produit produit = Produit.builder()
                    .code(code)
                    .libelle(faker.commerce().productName())
                    .estActif(true)
                    .prix(randomBigDecimal(10.0, 500.0))
                    .unite(unites.get(random.nextInt(unites.size())))
                    .build();
            produitRepository.save(produit);
        }
        log.info("✓ {} produits créés", count);
    }

    // ========================================================================
    // STOCKS (LOTS)
    // ========================================================================
    public void generateStocks(int count) {
        log.info("Génération de {} stocks (lots)...", count);
        List<Produit> produits = produitRepository.findAll();
        if (produits.isEmpty()) {
            log.error("Aucun produit trouvé. Générez d'abord les produits.");
            return;
        }

        Set<String> usedLots = new HashSet<>();
        for (int i = 0; i < count; i++) {
            String codeLot;
            do {
                codeLot = "LOT-" + String.format("%04d", i + 1);
            } while (usedLots.contains(codeLot));
            usedLots.add(codeLot);

            LocalDate dlc = randomFutureDate(30, 365);
            LocalDate dluo = dlc.plusDays(random.nextInt(90) + 30);

            Stock stock = Stock.builder()
                    .codeLot(codeLot)
                    .dateDlc(dlc)
                    .dateDluo(dluo)
                    .quantite(random.nextInt(900) + 100) // 100-1000
                    .produit(produits.get(random.nextInt(produits.size())))
                    .build();
            stockRepository.save(stock);
        }
        log.info("✓ {} stocks créés", count);
    }

    // ========================================================================
    // EMPLACEMENTS STOCK
    // ========================================================================
    public void generateEmplacementStocks(int count) {
        log.info("Génération de {} emplacements stock...", count);
        List<Stock> stocks = stockRepository.findAll();
        List<Emplacement> emplacements = emplacementRepository.findAll();
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();

        if (stocks.isEmpty() || emplacements.isEmpty() || utilisateurs.isEmpty()) {
            log.error("Données manquantes pour emplacements stock");
            return;
        }

        // Pour chaque stock, créer 1 à 3 emplacements dans le temps
        for (Stock stock : stocks) {
            int nbEmplacements = 1 + random.nextInt(Math.min(3, count / stocks.size() + 1));
            
            for (int i = 0; i < nbEmplacements; i++) {
                EmplacementStock emplacementStock = EmplacementStock.builder()
                        .dateCreation(randomPastDate(1, 365 - (i * 30)))
                        .utilisateur(utilisateurs.get(random.nextInt(utilisateurs.size())))
                        .emplacement(emplacements.get(random.nextInt(emplacements.size())))
                        .stock(stock)
                        .build();
                emplacementStockRepository.save(emplacementStock);
            }
        }
        log.info("✓ Emplacements stock générés pour tous les stocks");
    }

    // ========================================================================
    // MOUVEMENTS DE STOCK
    // ========================================================================
    public void generateMouvementsStock(int count) {
        log.info("Génération de {} mouvements de stock...", count);
        List<Stock> stocks = stockRepository.findAll();
        List<MvtStockType> types = mvtStockTypeRepository.findAll();
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();

        if (stocks.isEmpty() || types.isEmpty() || utilisateurs.isEmpty()) {
            log.error("Données manquantes pour mouvements stock");
            return;
        }

        for (int i = 0; i < count; i++) {
            MvtStock mvt = MvtStock.builder()
                    .quantite(random.nextInt(50) + 1)
                    .dateCreation(randomPastDate(1, 365))
                    .mvtStockType(types.get(random.nextInt(types.size())))
                    .stock(stocks.get(random.nextInt(stocks.size())))
                    .utilisateur(utilisateurs.get(random.nextInt(utilisateurs.size())))
                    .build();
            mvtStockRepository.save(mvt);
        }
        log.info("✓ {} mouvements de stock créés", count);
    }

    // ========================================================================
    // DEMANDES D'ACHAT
    // ========================================================================
    public void generateDemandesAchat(int count) {
        log.info("Génération de {} demandes d'achat...", count);
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();
        if (utilisateurs.isEmpty()) {
            log.error("Aucun utilisateur trouvé");
            return;
        }

        for (int i = 0; i < count; i++) {
            DemandeAchat demande = DemandeAchat.builder()
                    .dateCreation(randomPastDate(1, 180))
                    .description(faker.lorem().sentence())
                    .statut(random.nextInt(5)) // 0-4
                    .utilisateur(utilisateurs.get(random.nextInt(utilisateurs.size())))
                    .build();
            demandeAchatRepository.save(demande);
        }
        log.info("✓ {} demandes d'achat créées", count);
    }

    // ========================================================================
    // BONS DE COMMANDE
    // ========================================================================
    public void generateBonsCommande(int count) {
        log.info("Génération de {} bons de commande...", count);
        List<DemandeAchat> demandes = demandeAchatRepository.findAll();
        List<Fournisseur> fournisseurs = fournisseurRepository.findAll();
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();

        if (demandes.isEmpty() || fournisseurs.isEmpty() || utilisateurs.isEmpty()) {
            log.error("Données manquantes pour bons de commande");
            return;
        }

        for (int i = 0; i < count; i++) {
            BonCommande bc = BonCommande.builder()
                    .dateCreation(randomPastDate(1, 120))
                    .statut(random.nextInt(5)) // 0-4
                    .montant(randomBigDecimal(100.0, 10000.0))
                    .demandeAchat(demandes.get(random.nextInt(demandes.size())))
                    .fournisseur(fournisseurs.get(random.nextInt(fournisseurs.size())))
                    .utilisateur(utilisateurs.get(random.nextInt(utilisateurs.size())))
                    .build();
            bonCommandeRepository.save(bc);
        }
        log.info("✓ {} bons de commande créés", count);
    }

    // ========================================================================
    // BONS DE RÉCEPTION
    // ========================================================================
    public void generateBonsReception(int count) {
        log.info("Génération de {} bons de réception...", count);
        List<BonCommande> bonsCommande = bonCommandeRepository.findAll();
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();

        if (bonsCommande.isEmpty() || utilisateurs.isEmpty()) {
            log.error("Données manquantes pour bons de réception");
            return;
        }

        String[] statuts = {"En attente", "Reçu", "Partiellement reçu", "Refusé"};

        for (int i = 0; i < count; i++) {
            BonReception br = BonReception.builder()
                    .dateCreation(randomPastDate(1, 90))
                    .statut(statuts[random.nextInt(statuts.length)])
                    .bonCommande(bonsCommande.get(random.nextInt(bonsCommande.size())))
                    .utilisateur(utilisateurs.get(random.nextInt(utilisateurs.size())))
                    .build();
            bonReceptionRepository.save(br);
        }
        log.info("✓ {} bons de réception créés", count);
    }

    // ========================================================================
    // FACTURES PROFORMA
    // ========================================================================
    public void generateFacturesProforma(int count) {
        log.info("Génération de {} factures proforma...", count);
        List<Client> clients = clientRepository.findAll();
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();

        if (clients.isEmpty() || utilisateurs.isEmpty()) {
            log.error("Données manquantes pour factures proforma");
            return;
        }

        for (int i = 0; i < count; i++) {
            Client client = clients.get(random.nextInt(clients.size()));
            FactureProforma facture = FactureProforma.builder()
                    .dateCreation(randomPastDate(1, 180))
                    .nomClient(client.getNom() + " " + client.getPrenom())
                    .client(client)
                    .utilisateur(utilisateurs.get(random.nextInt(utilisateurs.size())))
                    .build();
            factureProformaRepository.save(facture);
        }
        log.info("✓ {} factures proforma créées", count);
    }

    // ========================================================================
    // MOUVEMENTS CAISSE
    // ========================================================================
    public void generateMouvementsCaisse(int count) {
        log.info("Génération de {} mouvements de caisse...", count);
        List<Caisse> caisses = caisseRepository.findAll();
        List<TypeMouvementCaisse> types = typeMouvementCaisseRepository.findAll();

        if (caisses.isEmpty() || types.isEmpty()) {
            log.error("Données manquantes pour mouvements caisse");
            return;
        }

        for (int i = 0; i < count; i++) {
            MouvementCaisse mvt = MouvementCaisse.builder()
                    .montant(randomBigDecimal(20.0, 5000.0))
                    .dateCreation(randomPastDate(1, 180))
                    .typeMouvementCaisse(types.get(random.nextInt(types.size())))
                    .caisse(caisses.get(random.nextInt(caisses.size())))
                    .build();
            mouvementCaisseRepository.save(mvt);
        }
        log.info("✓ {} mouvements de caisse créés", count);
    }

    // ========================================================================
    // UTILITAIRES
    // ========================================================================
    private BigDecimal randomBigDecimal(double min, double max) {
        double value = min + (max - min) * random.nextDouble();
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate randomPastDate(int minDays, int maxDays) {
        long days = minDays + random.nextInt(maxDays - minDays);
        Date date = faker.date().past(Math.toIntExact(days), TimeUnit.DAYS);
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private LocalDate randomFutureDate(int minDays, int maxDays) {
        long days = minDays + random.nextInt(maxDays - minDays);
        Date date = faker.date().future(Math.toIntExact(days), TimeUnit.DAYS);
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
