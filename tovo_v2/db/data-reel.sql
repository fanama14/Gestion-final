-- ============================================================================
-- DATA-REEL.SQL
-- DonnEes de base essentielles et sensibles
-- Ces donnEes DOIVENT être dEfinies manuellement (pas de gEnEration Faker)
-- ============================================================================

BEGIN;

	-- ============================================================================
	-- 1. ROLES (Rôles de sEcuritE)
	-- ============================================================================
	INSERT INTO role
		(libelle, valeur)
	VALUES
		('ADMIN', 100),
		('RESPONSABLE_ACHAT', 80),
		('RESPONSABLE_STOCK', 80),
		('RESPONSABLE_INVENTAIRE', 75),
		('RESPONSABLE_VENTES', 80),
		('RESPONSABLE_KPI', 70),
		('MAGASINIER', 40),
		('CAISSIER', 40),
		('UTILISATEUR', 20);

	-- ============================================================================
	-- 2. UTILISATEURS (Comptes système)
	-- ============================================================================
	INSERT INTO utilisateur
		(nom, email, mot_de_passe, est_actif)
	VALUES
		('Administrateur', 'admin@gestion-stock.local', 'admin123', true),
		('Sena 1', 'sena@gestion-stock.local', 'password', true),
		('Sena 2', 'sena2@gestion-stock.local', 'password', true),
		('Jordi', 'jordi@gestion-stock.local', 'password', true),
		('Laurent', 'laurent@gestion-stock.local', 'password', true),
		('Itokiana', 'itokiana@gestion-stock.local', 'password', true),
		('Nathan', 'nathan@gestion-stock.local', 'password', true),
		('Magasinier 1', 'magasinier1@gestion-stock.local', 'password', true),
		('Magasinier 2', 'magasinier2@gestion-stock.local', 'password', true),
		('Caissier 1', 'caissier1@gestion-stock.local', 'password', true);

	-- ============================================================================
	-- 3. UTILISATEUR_ROLE (Attribution des rôles)
	-- ============================================================================
	INSERT INTO utilisateur_role
		(date_creation, Id_utilisateur, Id_role)
	VALUES
		(CURRENT_DATE, 1, 1),
		-- Admin = ADMIN
		(CURRENT_DATE, 2, 2),
		-- Sena 1 = RESPONSABLE_ACHAT
		(CURRENT_DATE, 3, 2),
		-- Sena 2 = RESPONSABLE_ACHAT
		(CURRENT_DATE, 4, 3),
		-- Jordi = RESPONSABLE_STOCK
		(CURRENT_DATE, 5, 4),
		-- Laurent = RESPONSABLE_INVENTAIRE
		(CURRENT_DATE, 6, 5),
		-- Itokiana = RESPONSABLE_VENTES
		(CURRENT_DATE, 7, 6),
		-- Nathan = RESPONSABLE_KPI
		(CURRENT_DATE, 8, 7),
		-- Magasinier 1 = MAGASINIER
		(CURRENT_DATE, 9, 7),
		-- Magasinier 2 = MAGASINIER
		(CURRENT_DATE, 10, 8);
	-- Caissier 1 = CAISSIER

	-- ============================================================================
	-- 4. ROLE_DROIT (Permissions par rôle)
	-- ============================================================================
	INSERT INTO role_droit
		(table_name, action, date_creation, est_actif, Id_role)
	VALUES
		-- ADMIN: accès total
		('utilisateur', 'CRUD', CURRENT_DATE, true, 1),
		('role', 'READ', CURRENT_DATE, true, 1),
		('produit', 'CRUD', CURRENT_DATE, true, 1),
		('fournisseur', 'CRUD', CURRENT_DATE, true, 1),
		('client', 'CRUD', CURRENT_DATE, true, 1),
		('stock', 'CRUD', CURRENT_DATE, true, 1),
		('demande_achat', 'CRUD', CURRENT_DATE, true, 1),
		('bon_commande', 'CRUD', CURRENT_DATE, true, 1),
		('facture_fournisseur', 'CRUD', CURRENT_DATE, true, 1),
		('demande_achat', 'CRUD', CURRENT_DATE, true, 2),
		('bon_commande', 'CRUD', CURRENT_DATE, true, 2),
		('bon_reception', 'CRUD', CURRENT_DATE, true, 2),
		('facture_fournisseur', 'CRUD', CURRENT_DATE, true, 2),
		('fournisseur', 'CRUD', CURRENT_DATE, true, 2),
		('arcticle', 'READ', CURRENT_DATE, true, 2),
		('stock', 'CRUD', CURRENT_DATE, true, 3),
		('mvt_stock', 'CRUD', CURRENT_DATE, true, 3),
		('emplacement_stock', 'CRUD', CURRENT_DATE, true, 3),
		('produit', 'READ', CURRENT_DATE, true, 3),
		('reservation_stock', 'READ', CURRENT_DATE, true, 3),
		('campagne_inventaire', 'CRUD', CURRENT_DATE, true, 4),
		('comptage_inventaire', 'CRUD', CURRENT_DATE, true, 4),
		('ecart_inventaire', 'CRUD', CURRENT_DATE, true, 4),
		('ajustement_stock', 'CRUD', CURRENT_DATE, true, 4),
		('mvt_stock', 'READ', CURRENT_DATE, true, 4),
		('facture_proforma', 'CRUD', CURRENT_DATE, true, 5),
		('bon_commande_client', 'CRUD', CURRENT_DATE, true, 5),
		('client', 'CRUD', CURRENT_DATE, true, 5),
		('produit', 'READ', CURRENT_DATE, true, 5),
		('mouvement_caisse', 'CRUD', CURRENT_DATE, true, 5),
		('facture_payement', 'CRUD', CURRENT_DATE, true, 5),
		('demande_achat', 'READ', CURRENT_DATE, true, 6),
		('bon_commande', 'READ', CURRENT_DATE, true, 6),
		('stock', 'READ', CURRENT_DATE, true, 6),
		('facture_proforma', 'READ', CURRENT_DATE, true, 6),
		('mouvement_caisse', 'READ', CURRENT_DATE, true, 6),
		('mvt_stock', 'CREATE', CURRENT_DATE, true, 7),
		('stock', 'READ', CURRENT_DATE, true, 7),
		('emplacement_stock', 'READ', CURRENT_DATE, true, 7),
		('produit', 'READ', CURRENT_DATE, true, 7),
		('mouvement_caisse', 'CRUD', CURRENT_DATE, true, 8),
		('facture_payement', 'CRUD', CURRENT_DATE, true, 8),
		('facture_proforma', 'READ', CURRENT_DATE, true, 8),
		('stock', 'READ', CURRENT_DATE, true, 9),
		('produit', 'READ', CURRENT_DATE, true, 9),
		('facture_proforma', 'READ', CURRENT_DATE, true, 9);

	-- ============================================================================
	-- 5. URGENCE_DEMANDE (Niveaux d'urgence)
	-- ============================================================================
	INSERT INTO urgence_demande
		(libelle)
	VALUES
		('Normal'),
		('Urgent'),
		('Très urgent');

	INSERT INTO mode_payement
		(libelle)
	VALUES
		('Espèces'),
		('Virement'),
		('Chèque'),
		('Mobile Money');

	-- ============================================================================
	-- 6. TYPE_MOUVEMENT_CAISSE (Types de mouvement caisse)
	-- ============================================================================
	INSERT INTO type_mouvement_caisse
		(libelle)
	VALUES
		('Encaissement'),
		('Décaissement');

	-- ============================================================================
	-- 7. MVT_STOCK_TYPE (Types de mouvement de stock)
	-- ============================================================================
	INSERT INTO mvt_stock_type
		(libelle)
	VALUES
		('Entrée'),
		('Sortie'),
		('Transfert'),
		('Ajustement');

	-- ============================================================================
	-- 8. UNITE (UnitEs de mesure)
	-- ============================================================================
	INSERT INTO unite
		(libelle)
	VALUES
		('Pièce'),
		('Kilogramme'),
		('Litre'),
		('Mètre'),
		('Heure');

	-- ============================================================================
	-- 9. CAISSE (Caisses enregistreuses)
	-- ============================================================================
	INSERT INTO caisse
		(code, est_actif, date_creation)
	VALUES
		('CAISSE-001', true, CURRENT_DATE),
		('CAISSE-002', true, CURRENT_DATE);

	-- ============================================================================
	-- 10. SITE (Sites/Localisations)
	-- ============================================================================
	INSERT INTO site
		(libelle)
	VALUES
		('Site Principal'),
		('Site Secondaire');

	-- ============================================================================
	-- 11. DEPOT (Depots de stockage)
	-- ============================================================================
	INSERT INTO depot
		(nom, Id_site)
	VALUES
		('Depot Central', 1),
		('Depot Secours', 1),
		('Depot Regional', 2);

	-- ============================================================================
	-- 12. EMPLACEMENT (Emplacements en depot)
	-- ============================================================================
	INSERT INTO emplacement
		(code, est_actif, Id_depot)
	VALUES
		-- Depot Central
		('A1-01', true, 1),
		('A1-02', true, 1),
		('A1-03', true, 1),
		('A1-04', true, 1),
		('A1-05', true, 1),
		-- Depot Secours
		('B1-01', true, 2),
		('B1-02', true, 2),
		('B1-03', true, 2),
		('B1-04', true, 2),
		('B1-05', true, 2),
		-- Depot Regional
		('C1-01', true, 3),
		('C1-02', true, 3),
		('C1-03', true, 3),
		('C1-04', true, 3),
		('C1-05', true, 3);

	-- ============================================================================
	-- 13. STATUT_CAMPAGNE (Statuts des campagnes d'inventaire)
	-- ============================================================================
	INSERT INTO statut_campagne
		(libelle)
	VALUES
		('OUVERT'),
		('FERME'),
		('ANNULE');

	-- ============================================================================
	-- 14. STATUT_ECART (Statuts des Ecarts d'inventaire)
	-- ============================================================================
	INSERT INTO statut_ecart
		(libelle)
	VALUES
		('DETECTE'),
		('JUSTIFIE'),
		('RESOLU');

	-- ============================================================================
	-- 15. STATUT_AJUSTEMENT (Statuts des ajustements de stock)
	-- ============================================================================
	INSERT INTO statut_ajustement
		(libelle)
	VALUES
		('PROPOSE'),
		('APPROUVE'),
		('REJETE');

COMMIT;