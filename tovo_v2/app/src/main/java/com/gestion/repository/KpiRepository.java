package com.gestion.repository;

import com.gestion.entity.FactureProforma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface KpiRepository extends JpaRepository<FactureProforma, Long> {

    // ===============================
    // KPI ADMIN / Direction Générale
    // ===============================

    /**
     * Chiffre d'affaires par mois
     */
    @Query(value = """
        SELECT 
            DATE_TRUNC('month', fp.date_creation) AS mois,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0) AS chiffre_affaires
        FROM facture_proforma fp
        LEFT JOIN facture_proforma_fille fpf ON fp.id_facture_proforma = fpf.id_facture_proforma
        WHERE fp.date_creation >= :dateDebut
        GROUP BY DATE_TRUNC('month', fp.date_creation)
        ORDER BY mois DESC
        """, nativeQuery = true)
    List<Object[]> getChiffreAffairesParMois(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Chiffre d'affaires total sur une période
     */
    @Query(value = """
        SELECT COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0)
        FROM facture_proforma fp
        LEFT JOIN facture_proforma_fille fpf ON fp.id_facture_proforma = fpf.id_facture_proforma
        WHERE fp.date_creation BETWEEN :dateDebut AND :dateFin
        """, nativeQuery = true)
    BigDecimal getChiffreAffairesTotal(@Param("dateDebut") LocalDate dateDebut, @Param("dateFin") LocalDate dateFin);

    /**
     * Chiffre d'affaires par client
     */
    @Query(value = """
        SELECT 
            c.id_client,
            c.nom AS client_nom,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0) AS chiffre_affaires
        FROM facture_proforma fp
        JOIN client c ON fp.id_client = c.id_client
        LEFT JOIN facture_proforma_fille fpf ON fp.id_facture_proforma = fpf.id_facture_proforma
        WHERE fp.date_creation >= :dateDebut
        GROUP BY c.id_client, c.nom
        ORDER BY chiffre_affaires DESC
        LIMIT 20
        """, nativeQuery = true)
    List<Object[]> getChiffreAffairesParClient(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Marge brute par produit
     */
    @Query(value = """
        SELECT 
            p.id_produit,
            p.libelle AS produit,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0) AS ca,
            COALESCE(SUM(fpf.quantite * p.prix * 0.6), 0) AS cout,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire) - SUM(fpf.quantite * p.prix * 0.6), 0) AS marge_brute
        FROM facture_proforma_fille fpf
        JOIN produit p ON fpf.id_produit = p.id_produit
        JOIN facture_proforma fp ON fpf.id_facture_proforma = fp.id_facture_proforma
        WHERE fp.date_creation >= :dateDebut
        GROUP BY p.id_produit, p.libelle
        ORDER BY marge_brute DESC
        """, nativeQuery = true)
    List<Object[]> getMargesBruteParProduit(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Marge brute globale
     */
    @Query(value = """
        SELECT 
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0) AS ca,
            COALESCE(SUM(fpf.quantite * p.prix * 0.6), 0) AS cout,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire) - SUM(fpf.quantite * p.prix * 0.6), 0) AS marge_brute
        FROM facture_proforma_fille fpf
        JOIN produit p ON fpf.id_produit = p.id_produit
        JOIN facture_proforma fp ON fpf.id_facture_proforma = fp.id_facture_proforma
        WHERE fp.date_creation >= :dateDebut
        """, nativeQuery = true)
    List<Object[]> getMargeBruteGlobale(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Valeur stock par dépôt
     */
    @Query(value = """
        SELECT 
            d.nom AS depot,
            COALESCE(SUM(s.quantiter * p.prix), 0) AS valeur_stock,
            COUNT(DISTINCT s.id_stock) AS nombre_lots
        FROM stock s
        JOIN produit p ON s.id_produit = p.id_produit
        JOIN emplacement_stock es ON s.id_stock = es.id_stock
        JOIN emplacement e ON es.id_emplacement = e.id_emplacement
        JOIN depot d ON e.id_depot = d.id_depot
        WHERE s.quantiter > 0
        GROUP BY d.id_depot, d.nom
        ORDER BY valeur_stock DESC
        """, nativeQuery = true)
    List<Object[]> getValeurStockParDepot();

    /**
     * Valeur stock totale
     */
    @Query(value = """
        SELECT COALESCE(SUM(s.quantiter * p.prix), 0)
        FROM stock s
        JOIN produit p ON s.id_produit = p.id_produit
        WHERE s.quantiter > 0
        """, nativeQuery = true)
    BigDecimal getValeurStockTotale();

    /**
     * Rotation stock par produit
     */
    @Query(value = """
        WITH sorties AS (
            SELECT 
                p.id_produit,
                p.libelle,
                COALESCE(SUM(ms.quantiter * p.prix), 0) AS cogs
            FROM mvt_stock ms
            JOIN mvt_stock_type mst ON ms.id_mvt_stock_type = mst.id_mvt_stock_type
            JOIN stock s ON ms.id_stock = s.id_stock
            JOIN produit p ON s.id_produit = p.id_produit
            WHERE mst.libelle = 'Sortie'
              AND ms.date_creation >= :dateDebut
            GROUP BY p.id_produit, p.libelle
        ),
        stock_moy AS (
            SELECT 
                p.id_produit,
                COALESCE(AVG(s.quantiter * p.prix), 0) AS stock_moyen
            FROM stock s
            JOIN produit p ON s.id_produit = p.id_produit
            GROUP BY p.id_produit
        )
        SELECT 
            so.id_produit,
            so.libelle,
            so.cogs,
            sm.stock_moyen,
            CASE WHEN sm.stock_moyen > 0 THEN so.cogs / sm.stock_moyen ELSE 0 END AS rotation
        FROM sorties so
        JOIN stock_moy sm ON so.id_produit = sm.id_produit
        ORDER BY rotation DESC
        """, nativeQuery = true)
    List<Object[]> getRotationStockParProduit(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Top 5 surstocks (produits avec couverture > 6 mois)
     */
    @Query(value = """
        WITH consommation AS (
            SELECT 
                s.id_produit,
                COALESCE(AVG(ms.quantiter), 0) AS conso_mensuelle
            FROM mvt_stock ms
            JOIN mvt_stock_type mst ON ms.id_mvt_stock_type = mst.id_mvt_stock_type
            JOIN stock s ON ms.id_stock = s.id_stock
            WHERE mst.libelle = 'Sortie'
              AND ms.date_creation >= CURRENT_DATE - INTERVAL '3 months'
            GROUP BY s.id_produit
        )
        SELECT 
            p.id_produit,
            p.libelle,
            SUM(s.quantiter) AS stock_actuel,
            COALESCE(c.conso_mensuelle, 0.01) AS conso_mensuelle,
            CASE WHEN c.conso_mensuelle > 0 THEN SUM(s.quantiter) / c.conso_mensuelle ELSE 999 END AS mois_couverture,
            SUM(s.quantiter * p.prix) AS valeur_immobilisee,
            MIN(s.date_dlc) AS premiere_dlc
        FROM stock s
        JOIN produit p ON s.id_produit = p.id_produit
        LEFT JOIN consommation c ON p.id_produit = c.id_produit
        WHERE s.quantiter > 0
        GROUP BY p.id_produit, p.libelle, c.conso_mensuelle
        HAVING CASE WHEN c.conso_mensuelle > 0 THEN SUM(s.quantiter) / c.conso_mensuelle ELSE 999 END > 6
        ORDER BY valeur_immobilisee DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> getTopSurstocks();

    /**
     * Taux d'écarts inventaire par campagne
     */
    @Query(value = """
        SELECT 
            ci.id_campagne_inventaire,
            ci.description AS campagne,
            ci.date_debut,
            COUNT(cpt.id_comptage_inventaire) AS nombre_comptages,
            COUNT(ei.id_ecart_inventaire) AS nombre_ecarts,
            COALESCE(SUM(ABS(cpt.quantite_reelle - cpt.quantite_systeme)), 0) AS ecart_quantite,
            COALESCE(SUM(ABS(ei.valeur_ecart)), 0) AS ecart_valeur
        FROM campagne_inventaire ci
        LEFT JOIN comptage_inventaire cpt ON ci.id_campagne_inventaire = cpt.id_campagne_inventaire
        LEFT JOIN ecart_inventaire ei ON cpt.id_comptage_inventaire = ei.id_comptage_inventaire
        WHERE ci.date_debut >= :dateDebut
        GROUP BY ci.id_campagne_inventaire, ci.description, ci.date_debut
        ORDER BY ci.date_debut DESC
        """, nativeQuery = true)
    List<Object[]> getEcartsInventaireParCampagne(@Param("dateDebut") LocalDate dateDebut);

    // ===============================
    // KPI RESPONSABLE_ACHAT
    // ===============================

    /**
     * Cycle time DA -> BC par mois
     */
    @Query(value = """
        SELECT 
            DATE_TRUNC('month', bc.date_creation) AS mois,
            AVG(bc.date_creation - da.date_creation) AS moyenne_jours,
            COUNT(*) AS nombre_commandes
        FROM bon_commande bc
        JOIN demande_achat da ON bc.id_demande_achat = da.id_demande_achat
        WHERE bc.date_creation >= :dateDebut
        GROUP BY DATE_TRUNC('month', bc.date_creation)
        ORDER BY mois DESC
        """, nativeQuery = true)
    List<Object[]> getCycleTimeAchat(@Param("dateDebut") LocalDate dateDebut);

    /**
     * OTD par fournisseur (On-Time Delivery)
     */
    @Query(value = """
        SELECT 
            f.id_fournisseur,
            f.libelle AS fournisseur,
            COUNT(*) AS total_commandes,
            SUM(CASE WHEN br.date_creation <= bc.date_creation + INTERVAL '7 days' THEN 1 ELSE 0 END) AS a_temps,
            AVG(br.date_creation - bc.date_creation) AS delai_moyen
        FROM bon_commande bc
        JOIN bon_reception br ON bc.id_bon_commande = br.id_bon_commande
        JOIN fournisseur f ON bc.id_fournisseur = f.id_fournisseur
        WHERE bc.date_creation >= :dateDebut
        GROUP BY f.id_fournisseur, f.libelle
        ORDER BY total_commandes DESC
        """, nativeQuery = true)
    List<Object[]> getOTDParFournisseur(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Taux de conformité réception par fournisseur
     */
    @Query(value = """
        SELECT 
            f.id_fournisseur,
            f.libelle AS fournisseur,
            COUNT(DISTINCT br.id_bon_de_reception) AS total_receptions,
            -- Accept several textual variants for "conforme"/"valide" to be tolerant to DB data
            SUM(CASE WHEN (LOWER(br.statut) LIKE 'conform%' OR LOWER(br.statut) LIKE 'valid%') THEN 1 ELSE 0 END) AS conformes
        FROM bon_reception br
        JOIN bon_commande bc ON br.id_bon_commande = bc.id_bon_commande
        JOIN fournisseur f ON bc.id_fournisseur = f.id_fournisseur
        WHERE br.date_creation >= :dateDebut
        GROUP BY f.id_fournisseur, f.libelle
        ORDER BY total_receptions DESC
        """, nativeQuery = true)
    List<Object[]> getTauxConformiteParFournisseur(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Litiges factures par mois
     */
    @Query(value = """
        SELECT 
            DATE_TRUNC('month', ff.date_creation) AS mois,
            COUNT(*) AS total_factures,
            SUM(CASE WHEN ff.est_valide = false THEN 1 ELSE 0 END) AS avec_litige,
            COALESCE(SUM(CASE WHEN ff.est_valide = false THEN ABS(ff.montant - bc.montant) ELSE 0 END), 0) AS valeur_ecarts
        FROM facture_fournisseur ff
        JOIN bon_commande bc ON ff.id_bon_commande = bc.id_bon_commande
        WHERE ff.date_creation >= :dateDebut
        GROUP BY DATE_TRUNC('month', ff.date_creation)
        ORDER BY mois DESC
        """, nativeQuery = true)
    List<Object[]> getLitigesFacturesParMois(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Concentration fournisseurs
     */
    @Query(value = """
        WITH achats AS (
            SELECT 
                f.id_fournisseur,
                f.libelle,
                SUM(bc.montant) AS montant_total,
                COUNT(*) AS nombre_commandes
            FROM bon_commande bc
            JOIN fournisseur f ON bc.id_fournisseur = f.id_fournisseur
            WHERE bc.date_creation >= :dateDebut
            GROUP BY f.id_fournisseur, f.libelle
        )
        SELECT 
            a.id_fournisseur,
            a.libelle,
            a.montant_total,
            a.nombre_commandes,
            (a.montant_total / NULLIF((SELECT SUM(montant_total) FROM achats), 0) * 100) AS part_pct
        FROM achats a
        ORDER BY a.montant_total DESC
        """, nativeQuery = true)
    List<Object[]> getConcentrationFournisseurs(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Évolution prix par article
     */
    @Query(value = """
        SELECT 
            a.id_arcticle,
            a.libelle AS article,
            f.id_fournisseur,
            f.libelle AS fournisseur,
            fap.date_creation,
            fap.montant AS prix
        FROM fournisseur_article_prix fap
        JOIN arcticle a ON fap.id_arcticle = a.id_arcticle
        JOIN fournisseur f ON fap.id_fournisseur = f.id_fournisseur
        WHERE fap.date_creation >= :dateDebut
        ORDER BY a.libelle, fap.date_creation DESC
        """, nativeQuery = true)
    List<Object[]> getEvolutionPrixArticles(@Param("dateDebut") LocalDate dateDebut);

    // ===============================
    // KPI RESPONSABLE_STOCK
    // ===============================

    /**
     * Précision stock (dernière campagne)
     */
    @Query(value = """
        SELECT 
            p.id_produit,
            p.libelle AS produit,
            ci.quantite_systeme,
            ci.quantite_reelle,
            ABS(ci.quantite_reelle - ci.quantite_systeme) AS ecart
        FROM comptage_inventaire ci
        JOIN stock s ON ci.id_stock = s.id_stock
        JOIN produit p ON s.id_produit = p.id_produit
        JOIN campagne_inventaire camp ON ci.id_campagne_inventaire = camp.id_campagne_inventaire
        -- choose the most recent campaign that actually has comptage_inventaire rows
        WHERE camp.date_debut = (
            SELECT MAX(ci.date_debut)
            FROM campagne_inventaire ci
            WHERE EXISTS (
                SELECT 1 FROM comptage_inventaire cpt WHERE cpt.id_campagne_inventaire = ci.id_campagne_inventaire
            )
        )
        ORDER BY ecart DESC
        """, nativeQuery = true)
    List<Object[]> getPrecisionStockDerniereCampagne();

    /**
     * Obsolescence / Péremption
     */
    @Query(value = """
        WITH dernier_mvt AS (
            SELECT 
                s.id_stock,
                MAX(ms.date_creation) AS derniere_sortie
            FROM stock s
            LEFT JOIN mvt_stock ms ON s.id_stock = ms.id_stock
            LEFT JOIN mvt_stock_type mst ON ms.id_mvt_stock_type = mst.id_mvt_stock_type
            WHERE mst.libelle = 'Sortie'
            GROUP BY s.id_stock
        )
        SELECT 
            s.id_stock,
            p.id_produit,
            p.libelle AS produit,
            s.code_lot,
            s.quantiter AS stock_actuel,
            s.date_dlc,
            CURRENT_DATE - dm.derniere_sortie AS jours_sans_mvt,
            s.quantiter * p.prix AS valeur_risque
        FROM stock s
        JOIN produit p ON s.id_produit = p.id_produit
        LEFT JOIN dernier_mvt dm ON s.id_stock = dm.id_stock
        WHERE s.quantiter > 0
          AND (
              (s.date_dlc IS NOT NULL AND s.date_dlc <= CURRENT_DATE + INTERVAL '90 days')
              OR CURRENT_DATE - dm.derniere_sortie > 90
              OR dm.derniere_sortie IS NULL
          )
        ORDER BY valeur_risque DESC
        """, nativeQuery = true)
    List<Object[]> getStocksObsolescenceRisque();

    /**
     * Productivité préparation par magasinier
     */
    @Query(value = """
        SELECT 
            u.id_utilisateur,
            u.nom AS magasinier,
            DATE_TRUNC('day', ms.date_creation) AS jour,
            COUNT(DISTINCT ms.id_mvt_stock) AS lignes_preparees
        FROM mvt_stock ms
        JOIN mvt_stock_type mst ON ms.id_mvt_stock_type = mst.id_mvt_stock_type
        JOIN utilisateur u ON ms.id_utilisateur = u.id_utilisateur
        WHERE mst.libelle = 'Sortie'
          AND ms.date_creation >= :dateDebut
        GROUP BY u.id_utilisateur, u.nom, DATE_TRUNC('day', ms.date_creation)
        ORDER BY jour DESC, lignes_preparees DESC
        """, nativeQuery = true)
    List<Object[]> getProductiviteParMagasinier(@Param("dateDebut") LocalDate dateDebut);

    // ===============================
    // KPI RESPONSABLE_VENTES
    // ===============================

    /**
     * Statut des commandes clients (basé sur facture_proforma)
     * Assume un modèle simple sans colonne statut explicite dans facture_proforma.
     * Catégorise comme : EN_COURS (default), LIVRÉE (si reçue), EN_ATTENTE (si récente)
     */
    @Query(value = """
                SELECT 
                        CASE
                            WHEN b.statut = 2 THEN 'LIVRÉ'
                            WHEN b.statut = -1 THEN 'ANNULÉ'
                            WHEN b.statut = 1 THEN 'VALIDÉ'
                            WHEN b.statut = 0 THEN 'EN_COURS'
                            ELSE 'EN_COURS'
                        END AS statut_commande,
                        COUNT(DISTINCT fp.id_facture_proforma) AS nombre,
                        COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0) AS valeur
                FROM facture_proforma fp
                LEFT JOIN facture_proforma_fille fpf ON fp.id_facture_proforma = fpf.id_facture_proforma
                LEFT JOIN (
                    SELECT id_facture_proforma, MAX(statut) AS statut
                    FROM bon_commande_client
                    GROUP BY id_facture_proforma
                ) b ON b.id_facture_proforma = fp.id_facture_proforma
                WHERE fp.date_creation >= :dateDebut
                GROUP BY
                    CASE
                        WHEN b.statut = 2 THEN 'LIVRÉ'
                        WHEN b.statut = -1 THEN 'ANNULÉ'
                        WHEN b.statut = 1 THEN 'VALIDÉ'
                        WHEN b.statut = 0 THEN 'EN_COURS'
                        ELSE 'EN_COURS'
                    END
                ORDER BY nombre DESC
        """, nativeQuery = true)
    List<Object[]> getStatutCommandesClients(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Taux d'annulation par mois
     */
    @Query(value = """
        SELECT 
            DATE_TRUNC('month', bcc.date_creation) AS mois,
            COUNT(*) AS total,
            SUM(CASE WHEN bcc.statut = -1 THEN 1 ELSE 0 END) AS annulees
        FROM bon_commande_client bcc
        WHERE bcc.date_creation >= :dateDebut
        GROUP BY DATE_TRUNC('month', bcc.date_creation)
        ORDER BY mois DESC
        """, nativeQuery = true)
    List<Object[]> getTauxAnnulationParMois(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Remises accordées
     */
    @Query(value = """
        SELECT 
            u.id_utilisateur,
            u.nom AS commercial,
            c.id_client,
            c.nom AS client,
            p.id_produit,
            p.libelle AS produit,
            p.prix AS prix_catalogue,
            fpf.prix_unitaire AS prix_facture,
            ((p.prix - fpf.prix_unitaire) / NULLIF(p.prix, 0) * 100) AS remise_pct
        FROM facture_proforma_fille fpf
        JOIN facture_proforma fp ON fpf.id_facture_proforma = fp.id_facture_proforma
        JOIN produit p ON fpf.id_produit = p.id_produit
        JOIN client c ON fp.id_client = c.id_client
        JOIN utilisateur u ON fp.id_utilisateur = u.id_utilisateur
        WHERE fp.date_creation >= :dateDebut
          AND fpf.prix_unitaire < p.prix
        ORDER BY remise_pct DESC
        LIMIT 50
        """, nativeQuery = true)
    List<Object[]> getRemisesAccordees(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Backlog (commandes non servies par manque de stock)
     */
    @Query(value = """
        SELECT 
            p.id_produit,
            p.libelle AS produit,
            COUNT(DISTINCT fp.id_facture_proforma) AS commandes_en_attente,
            SUM(fpf.quantite) AS quantite_demandee,
            COALESCE((SELECT SUM(s.quantiter) FROM stock s WHERE s.id_produit = p.id_produit), 0) AS stock_dispo,
            SUM(fpf.quantite * fpf.prix_unitaire) AS ca_potentiel
        FROM facture_proforma fp
        JOIN facture_proforma_fille fpf ON fp.id_facture_proforma = fpf.id_facture_proforma
        JOIN produit p ON fpf.id_produit = p.id_produit
        LEFT JOIN facture_payement fpay ON fp.id_facture_proforma = fpay.id_facture_proforma
        WHERE fpay.id_facture_payement IS NULL
          AND fp.date_creation >= :dateDebut
        GROUP BY p.id_produit, p.libelle
        HAVING SUM(fpf.quantite) > COALESCE((SELECT SUM(s.quantiter) FROM stock s WHERE s.id_produit = p.id_produit), 0)
        ORDER BY ca_potentiel DESC
        """, nativeQuery = true)
    List<Object[]> getBacklogNonServi(@Param("dateDebut") LocalDate dateDebut);

    // ===============================
    // KPI RESPONSABLE_INVENTAIRE
    // ===============================

    /**
     * Avancement campagnes inventaire
     */
    @Query(value = """
        SELECT 
            ci.id_campagne_inventaire,
            ci.description AS campagne,
            sc.libelle AS statut,
            ci.date_debut,
            ci.date_fin,
            COUNT(DISTINCT cd.id_depot) AS depots_cibles,
            COUNT(cpt.id_comptage_inventaire) AS comptages_realises
        FROM campagne_inventaire ci
        JOIN statut_campagne sc ON ci.id_statut_campagne = sc.id_statut_campagne
        LEFT JOIN campagne_depot cd ON ci.id_campagne_inventaire = cd.id_campagne_inventaire
        LEFT JOIN comptage_inventaire cpt ON ci.id_campagne_inventaire = cpt.id_campagne_inventaire
        WHERE ci.date_debut >= :dateDebut
        GROUP BY ci.id_campagne_inventaire, ci.description, sc.libelle, ci.date_debut, ci.date_fin
        ORDER BY ci.date_debut DESC
        """, nativeQuery = true)
    List<Object[]> getAvancementCampagnes(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Écarts par statut
     */
    @Query(value = """
        SELECT 
            se.libelle AS statut,
            COUNT(*) AS nombre,
            COALESCE(SUM(ABS(ei.ecart)), 0) AS ecart_quantite,
            COALESCE(SUM(ABS(ei.valeur_ecart)), 0) AS ecart_valeur,
            COUNT(aj.id_ajustement_stock) AS ajustements_proposes,
            SUM(CASE WHEN sa.libelle = 'APPROUVÉ' THEN 1 ELSE 0 END) AS ajustements_approuves
        FROM ecart_inventaire ei
        JOIN statut_ecart se ON ei.id_statut_ecart = se.id_statut_ecart
        LEFT JOIN ajustement_stock aj ON ei.id_ecart_inventaire = aj.id_ecart_inventaire
        LEFT JOIN statut_ajustement sa ON aj.id_statut_ajustement = sa.id_statut_ajustement
        WHERE ei.date_detection >= :dateDebut
        GROUP BY se.id_statut_ecart, se.libelle
        ORDER BY nombre DESC
        """, nativeQuery = true)
    List<Object[]> getEcartsParStatut(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Ajustements en attente
     */
    @Query(value = """
        SELECT COUNT(*) 
        FROM ajustement_stock aj
        JOIN statut_ajustement sa ON aj.id_statut_ajustement = sa.id_statut_ajustement
        WHERE sa.libelle = 'PROPOSÉ'
        """, nativeQuery = true)
    Long countAjustementsEnAttente();

    // ===============================
    // KPI RESPONSABLE_KPI / Finance
    // ===============================

    /**
     * Factures fournisseurs bloquées
     */
    @Query(value = """
        SELECT 
            f.id_fournisseur,
            f.libelle AS fournisseur,
            ff.date_creation,
            bc.montant AS montant_bc,
            ff.montant AS montant_facture,
            ABS(ff.montant - bc.montant) AS ecart
        FROM facture_fournisseur ff
        JOIN bon_commande bc ON ff.id_bon_commande = bc.id_bon_commande
        JOIN fournisseur f ON bc.id_fournisseur = f.id_fournisseur
        WHERE ff.est_valide = false
          AND ff.date_creation >= :dateDebut
        ORDER BY ecart DESC
        """, nativeQuery = true)
    List<Object[]> getFacturesBloquees(@Param("dateDebut") LocalDate dateDebut);

    /**
     * Compte factures bloquées
     */
    @Query(value = """
        SELECT COUNT(*), COALESCE(SUM(ff.montant), 0)
        FROM facture_fournisseur ff
        WHERE ff.est_valide = false
        """, nativeQuery = true)
    List<Object[]> countFacturesBloquees();

    /**
     * Variation de marge par mois
     */
    @Query(value = """
        SELECT 
            DATE_TRUNC('month', fp.date_creation) AS mois,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire), 0) AS ca,
            COALESCE(SUM(fpf.quantite * p.prix * 0.6), 0) AS cout,
            COALESCE(SUM(fpf.quantite * fpf.prix_unitaire) - SUM(fpf.quantite * p.prix * 0.6), 0) AS marge_brute
        FROM facture_proforma fp
        LEFT JOIN facture_proforma_fille fpf ON fp.id_facture_proforma = fpf.id_facture_proforma
        LEFT JOIN produit p ON fpf.id_produit = p.id_produit
        WHERE fp.date_creation >= :dateDebut
        GROUP BY DATE_TRUNC('month', fp.date_creation)
        ORDER BY mois DESC
        """, nativeQuery = true)
    List<Object[]> getVariationMargeParMois(@Param("dateDebut") LocalDate dateDebut);

    // ===============================
    // Compteurs généraux
    // ===============================

    @Query(value = "SELECT COUNT(*) FROM demande_achat WHERE statut = 1", nativeQuery = true)
    Long countDemandesAchatEnCours();

    @Query(value = "SELECT COUNT(*) FROM bon_commande WHERE statut IN (0, 1)", nativeQuery = true)
    Long countCommandesFournisseursEnCours();

    @Query(value = "SELECT COUNT(*) FROM bon_commande_client WHERE statut = 0", nativeQuery = true)
    Long countCommandesClientEnCours();

    @Query(value = "SELECT COUNT(*) FROM bon_commande_client WHERE statut = 2", nativeQuery = true)
    Long countCommandesClientLivrees();

    @Query(value = "SELECT COUNT(*) FROM campagne_inventaire ci JOIN statut_campagne sc ON ci.id_statut_campagne = sc.id_statut_campagne WHERE sc.libelle = 'OUVERT'", nativeQuery = true)
    Long countCampagnesOuvertes();

    @Query(value = "SELECT COUNT(*) FROM ecart_inventaire ei JOIN statut_ecart se ON ei.id_statut_ecart = se.id_statut_ecart WHERE se.libelle != 'RÉSOLU'", nativeQuery = true)
    Long countEcartsNonResolus();
}
