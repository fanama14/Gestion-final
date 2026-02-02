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

-- DONNEES FOURNISSEURS --
INSERT INTO fournisseur (libelle) VALUES
('SOMACODIS'),
('STAR Madagascar'),
('SOCOLAIT'),
('SIPROMAD'),
('Grossiste Analakely'),
('Import Export Mada'),
('Holcim Madagascar'),
('Ocean Trade'),
('Pharmalagasy');

-- DONNEES ARTICLES --
INSERT INTO arcticle (libelle) VALUES
('Riz importé 5kg'),
('Huile végétale 1L'),
('Sucre blanc 1kg'),
('Ciment CPJ 50kg'),
('Lait en poudre 400g'),
('Savon 200g'),
('Jus naturel 1L'),
('Pâtes 500g'),
('Paracétamol 500mg'),
('Eau minérale 1.5L');

-- DONNEES PRODUITS --
INSERT INTO produit
(code, libelle, est_actif, prix, seuil_alerte, seuil_critique,
 gestion_lot, gestion_dlc, Id_unite)
VALUES
('PRD-001','Riz importé 5kg', true, 12000, 50, 20, true, true, 2),
('PRD-002','Huile végétale 1L', true, 8000, 40, 15, true, true, 3),
('PRD-003','Sucre blanc 1kg', true, 3500, 60, 25, true, true, 2),
('PRD-004','Ciment CPJ 50kg', true, 32000, 30, 10, true, false, 2),
('PRD-005','Lait en poudre 400g', true, 22000, 30, 10, true, true, 2),
('PRD-006','Savon 200g', true, 1500, 100, 40, true, false, 1),
('PRD-007','Jus naturel 1L', true, 3000, 70, 30, true, true, 3),
('PRD-008','Pâtes 500g', true, 2500, 90, 40, true, true, 2),
('PRD-009','Paracétamol 500mg', true, 500, 200, 80, true, true, 1),
('PRD-010','Eau minérale 1.5L', true, 1200, 150, 60, true, true, 3);


-- DONNEES FOURNISSEURS_ARTICLES_PRIX -- 
INSERT INTO fournisseur_article_prix
(montant, date_creation, est_actif, Id_arcticle, Id_fournisseur)
VALUES
-- Fournisseur 1 (SOMACODIS) - tous les articles
(11000, CURRENT_DATE, true, 1, 1),
(7500, CURRENT_DATE, true, 2, 1),
(3200, CURRENT_DATE, true, 3, 1),
(30000, CURRENT_DATE, true, 4, 1),
(21000, CURRENT_DATE, true, 5, 1),
(1400, CURRENT_DATE, true, 6, 1),
(2800, CURRENT_DATE, true, 7, 1),
(2300, CURRENT_DATE, true, 8, 1),
(400, CURRENT_DATE, true, 9, 1),
(1000, CURRENT_DATE, true, 10, 1),
-- Fournisseur 2 (STAR Madagascar) - tous les articles
(11000, CURRENT_DATE, true, 1, 2),
(7500, CURRENT_DATE, true, 2, 2),
(3200, CURRENT_DATE, true, 3, 2),
(30000, CURRENT_DATE, true, 4, 2),
(21000, CURRENT_DATE, true, 5, 2),
(1400, CURRENT_DATE, true, 6, 2),
(2800, CURRENT_DATE, true, 7, 2),
(2300, CURRENT_DATE, true, 8, 2),
(400, CURRENT_DATE, true, 9, 2),
(1000, CURRENT_DATE, true, 10, 2),
-- Fournisseur 3 (SOCOLAIT) - tous les articles
(11000, CURRENT_DATE, true, 1, 3),
(7500, CURRENT_DATE, true, 2, 3),
(3200, CURRENT_DATE, true, 3, 3),
(30000, CURRENT_DATE, true, 4, 3),
(21000, CURRENT_DATE, true, 5, 3),
(1400, CURRENT_DATE, true, 6, 3),
(2800, CURRENT_DATE, true, 7, 3),
(2300, CURRENT_DATE, true, 8, 3),
(400, CURRENT_DATE, true, 9, 3),
(1000, CURRENT_DATE, true, 10, 3),
-- Fournisseur 4 (SIPROMAD) - tous les articles
(11000, CURRENT_DATE, true, 1, 4),
(7500, CURRENT_DATE, true, 2, 4),
(3200, CURRENT_DATE, true, 3, 4),
(30000, CURRENT_DATE, true, 4, 4),
(21000, CURRENT_DATE, true, 5, 4),
(1400, CURRENT_DATE, true, 6, 4),
(2800, CURRENT_DATE, true, 7, 4),
(2300, CURRENT_DATE, true, 8, 4),
(400, CURRENT_DATE, true, 9, 4),
(1000, CURRENT_DATE, true, 10, 4),
-- Fournisseur 5 (Grossiste Analakely) - articles 1,2
(11000, CURRENT_DATE, true, 1, 5),
(7500, CURRENT_DATE, true, 2, 5),
-- Fournisseur 6 (Import Export Mada) - articles 3,4
(3200, CURRENT_DATE, true, 3, 6),
(30000, CURRENT_DATE, true, 4, 6),
-- Fournisseur 7 (Holcim Madagascar) - articles 5,6
(21000, CURRENT_DATE, true, 5, 7),
(1400, CURRENT_DATE, true, 6, 7),
-- Fournisseur 8 (Ocean Trade) - articles 7,8
(2800, CURRENT_DATE, true, 7, 8),
(2300, CURRENT_DATE, true, 8, 8),
-- Fournisseur 9 (Pharmalagasy) - articles 9,10
(400, CURRENT_DATE, true, 9, 9),
(1000, CURRENT_DATE, true, 10, 9);


-- DONNEES LOTS --
INSERT INTO lot
(code_lot, numero_lot_fournisseur, date_creation, date_reception,
 date_dlc, origine, est_bloque,
 id_produit, id_fournisseur, id_utilisateur)
VALUES

('LOT-001','F-7788','2026-01-05','2026-01-05',
 '2027-01-05','France',false,1,1,4),

('LOT-002','H-2026','2026-01-10','2026-01-10',
 '2027-01-10','Turquie',false,2,2,4),

('LOT-003','S-100','2026-01-15','2026-01-15',
 '2028-01-15','Madagascar',false,3,5,8),

('LOT-004','CIM-01','2026-01-20','2026-01-20',
 NULL,'Madagascar',false,4,7,8),

('LOT-005','LAIT-9','2026-01-25','2026-01-25',
 '2027-01-25','France',false,5,3,4),

('LOT-006','JUS-2026','2026-01-05','2026-01-05',
 '2026-07-05','France',false,7,2,8),

('LOT-007','PATES-1','2026-01-10','2026-01-10',
 '2028-01-10','Italie',false,8,1,4),

('LOT-008','PARA-500','2026-01-15','2026-01-15',
 '2028-01-15','Inde',false,9,9,8),

('LOT-009','EAU-15L','2026-01-20','2026-01-20',
 '2027-01-20','Madagascar',false,10,6,4),

('LOT-010','SAV-001','2026-01-25','2026-01-25',
 NULL,'Madagascar',false,6,4,4);



-- DONNEES STOCKS --
INSERT INTO stock
(code_lot, date_dlc, quantiter, prix_unitaire,
 valeur_stock, statut, date_creation,
 Id_produit, Id_emplacement, Id_lot)
VALUES

('LOT-001','2027-01-05',120,12000,1440000,'DISPONIBLE','2026-01-05',1,1,1),

('LOT-002','2027-01-10',80,8000,640000,'DISPONIBLE','2026-01-10',2,2,2),

('LOT-003','2028-01-15',200,3500,700000,'DISPONIBLE','2026-01-15',3,3,3),

('LOT-004',NULL,40,32000,1280000,'DISPONIBLE','2026-01-20',4,6,4),

('LOT-005','2027-01-25',60,22000,1320000,'DISPONIBLE','2026-01-25',5,11,5),

('LOT-006','2026-07-05',100,3000,300000,'DISPONIBLE','2026-01-05',7,5,6),

('LOT-007','2028-01-10',100,2500,250000,'DISPONIBLE','2026-01-10',8,7,7),

('LOT-008','2028-01-15',100,500,50000,'DISPONIBLE','2026-01-15',9,8,8),

('LOT-009','2027-01-20',100,1200,120000,'DISPONIBLE','2026-01-20',10,9,9),

('LOT-010',NULL,150,1500,225000,'DISPONIBLE','2026-01-25',6,10,10);



-- DONNES EMPLACEMENT STOKS --
INSERT INTO emplacement_stock
(date_creation, Id_utilisateur, Id_emplacement, Id_stock)
VALUES
('2026-01-05', 4, 1, 1),
('2026-01-10', 4, 2, 2),
('2026-01-15', 8, 3, 3),
('2026-01-20', 8, 6, 4),
('2026-01-25', 4, 11, 5),
('2026-01-05', 8, 5, 6),
('2026-01-10', 4, 7, 7),
('2026-01-15', 8, 8, 8),
('2026-01-20', 4, 9, 9),
('2026-01-25', 4, 10, 10);



-- DONNEES MVT STOCKS --
INSERT INTO mvt_stock
(reference, quantiter, date_creation, date_heure_creation,
 motif, prix_unitaire, valeur_mouvement,
 Id_mvt_stock_type, Id_stock, Id_utilisateur,
 Id_emplacement_source, Id_emplacement_destination)
VALUES

-- Entrées par Jordi (RESPONSABLE_STOCK)
('ENT-001',120,'2026-01-05','2026-01-05 10:00:00',
 'Réception fournisseur',12000,1440000,
 1,1,4,NULL,1),

('ENT-002',80,'2026-01-10','2026-01-10 10:00:00',
 'Réception fournisseur',8000,640000,
 1,2,4,NULL,2),

('ENT-003',100,'2026-01-05','2026-01-05 11:00:00',
 'Réception fournisseur',3000,300000,
 1,6,8,NULL,5),

('ENT-004',100,'2026-01-10','2026-01-10 11:00:00',
 'Réception fournisseur',2500,250000,
 1,7,4,NULL,7),

('ENT-005',100,'2026-01-15','2026-01-15 10:00:00',
 'Réception fournisseur',500,50000,
 1,8,8,NULL,8),

('ENT-006',100,'2026-01-20','2026-01-20 10:00:00',
 'Réception fournisseur',1200,120000,
 1,9,4,NULL,9),

('ENT-007',150,'2026-01-25','2026-01-25 10:00:00',
 'Réception fournisseur',1500,225000,
 1,10,4,NULL,10),

-- Sortie par Magasinier 1
('SOR-001',10,'2026-01-15','2026-01-15 14:00:00',
 'Vente comptoir',12000,120000,
 2,1,8,1,NULL),

-- Transfert inter dépôt
('TRF-001',20,'2026-01-20','2026-01-20 15:00:00',
 'Transfert vers régional',3500,70000,
 3,3,8,3,11);



-- DONNEES CLIENTS --
INSERT INTO client (nom, prenom, telephone) VALUES
('RAKOTO','Andry','0340000001'),
('RABE','Mialy','0340000002'),
('DUPONT','Jean','0320000003'),
('DURAND','Claire','0330000004'),
('RAZAFY','Tiana','0340000005'),
('ANDRIANA','Zo','0340000006');


COMMIT;