-- ============================================================================
-- DATA-TESTKPI-SIMPLE.SQL
-- Donnees de test simples et fiables pour tester les KPIs
-- Prerequis: data-reel.sql doit etre execute avant
-- ============================================================================

BEGIN;

-- ============================================================================
-- 1. PRODUITS (20 produits simples)
-- ============================================================================
INSERT INTO produit (code, libelle, prix, est_actif, Id_unite) VALUES
	('PROD-001', 'Riz 25kg', 45000, true, 1),
	('PROD-002', 'Huile 5L', 18000, true, 3),
	('PROD-003', 'Sucre 50kg', 75000, true, 2),
	('PROD-004', 'Farine 25kg', 35000, true, 2),
	('PROD-005', 'Sel 1kg', 1500, true, 2),
	('PROD-006', 'Pates 500g', 2500, true, 1),
	('PROD-007', 'Lait Poudre 400g', 12000, true, 1),
	('PROD-008', 'Cafe 250g', 8000, true, 1),
	('PROD-009', 'The 100g', 5000, true, 1),
	('PROD-010', 'Sardines 125g', 3500, true, 1),
	('PROD-011', 'Tomate 400g', 4500, true, 1),
	('PROD-012', 'Haricots 1kg', 6000, true, 2),
	('PROD-013', 'Lentilles 1kg', 7000, true, 2),
	('PROD-014', 'Beurre 250g', 9000, true, 1),
	('PROD-015', 'Fromage 200g', 15000, true, 1),
	('PROD-016', 'Yaourt Pack 4', 5000, true, 1),
	('PROD-017', 'Oeufs Plateau 30', 12000, true, 1),
	('PROD-018', 'Poulet Congele', 18000, true, 2),
	('PROD-019', 'Boeuf 1kg', 25000, true, 2),
	('PROD-020', 'Poisson 1kg', 20000, true, 2);

-- ============================================================================
-- 2. ARTICLES
-- ============================================================================
INSERT INTO arcticle (libelle) VALUES
	('Article Riz 25kg'),
	('Article Huile 5L'),
	('Article Sucre 50kg'),
	('Article Farine 25kg'),
	('Article Sel 1kg'),
	('Article Pates 500g'),
	('Article Lait Poudre 400g'),
	('Article Cafe 250g'),
	('Article The 100g'),
	('Article Sardines 125g'),
	('Article Tomate 400g'),
	('Article Haricots 1kg'),
	('Article Lentilles 1kg'),
	('Article Beurre 250g'),
	('Article Fromage 200g'),
	('Article Yaourt Pack 4'),
	('Article Oeufs Plateau 30'),
	('Article Poulet Congele'),
	('Article Boeuf 1kg'),
	('Article Poisson 1kg');

-- ============================================================================
-- 8bis. FOURNISSEURS (30 suppliers needed by bon_commande)
-- ============================================================================
INSERT INTO fournisseur (libelle) VALUES
	('TechDistrib SA'),
	('FoodSupply Ltd'),
	('LogisticsDirect'),
	('GlobalTrade Inc'),
	('Premier Distribution'),
	('FastShip Logistics'),
	('Quality Imports'),
	('Bulk Suppliers Co'),
	('Trade Finance Group'),
	('Commerce Hub'),
	('Supply Chain Pro'),
	('Global Sourcing'),
	('Import Export Plus'),
	('Direct Factory'),
	('Wholesale Center'),
	('B2B Trading'),
	('Premium Distributors'),
	('Logistics Alliance'),
	('Commercial Partners'),
	('Strategic Suppliers'),
	('Industry Leaders'),
	('National Distributors'),
	('Eastern Trade'),
	('Western Merchants'),
	('Central Commerce'),
	('Regional Providers'),
	('Continental Trade'),
	('Maritime Shipping'),
	('Air Cargo Solutions'),
	('UltraSupply Madagascar');
	
-- ============================================================================
-- 3. PRIX FOURNISSEURS (généré à partir des articles existants)
-- Utilise un SELECT pour garantir que les Id_arcticle référencés existent
-- et répartit les articles entre les fournisseurs 1..30 de façon déterministe.
-- ============================================================================
WITH a_rn AS (
	SELECT Id_arcticle, ROW_NUMBER() OVER (ORDER BY Id_arcticle) AS rn
	FROM arcticle
)
-- Use a lateral lookup into the existing `fournisseur` rows so we never
-- insert an Id_fournisseur that doesn't exist. If no fournisseurs exist
-- the lateral join returns no rows and nothing is inserted (safe).
INSERT INTO fournisseur_article_prix (date_creation, montant, est_actif, Id_fournisseur, Id_arcticle)
SELECT
	CURRENT_DATE,
	(1000 + (a.rn * 500))::NUMERIC(15,2) AS montant,
	true,
	f.Id_fournisseur,
	a.Id_arcticle
FROM a_rn a
JOIN LATERAL (
	SELECT Id_fournisseur
	FROM fournisseur
	ORDER BY Id_fournisseur
	OFFSET ((a.rn - 1) % GREATEST((SELECT COUNT(*) FROM fournisseur), 1))
	LIMIT 1
) f ON true;

-- ============================================================================
-- 3bis. SITES, DEPOTS, EMPLACEMENTS, LOTS
-- Ajout de donnees pour les depots et lots utilises par les tests
-- ============================================================================

-- Sites
INSERT INTO site (libelle) VALUES
	('Site Central'),
	('Site Sud');

-- Depots (associes aux sites)
INSERT INTO depot (nom, Id_site) VALUES
	('Depot Central A', 1),
	('Depot Central B', 1),
	('Depot Nord', 2),
	('Depot Ouest', 2);

-- Emplacements (associes aux depots)
INSERT INTO emplacement (code, est_actif, Id_depot) VALUES
	('E-CENT-A', true, 1),
	('E-CENT-B', true, 2),
	('E-NORD-1', true, 3),
	('E-OUEST-1', true, 4);

-- Lots (un lot par produit pour simplifier les tests)
INSERT INTO lot (code_lot, numero_lot_fournisseur, date_reception, date_dlc, date_fabrication, origine, Id_produit, Id_fournisseur)
VALUES
	('LOT-001','NL-001', CURRENT_DATE - INTERVAL '6 months', CURRENT_DATE + INTERVAL '6 months', CURRENT_DATE - INTERVAL '7 months', 'Import', 1, 1),
	('LOT-002','NL-002', CURRENT_DATE - INTERVAL '5 months', CURRENT_DATE + INTERVAL '8 months', CURRENT_DATE - INTERVAL '6 months', 'Local', 2, 2),
	('LOT-003','NL-003', CURRENT_DATE - INTERVAL '4 months', CURRENT_DATE + INTERVAL '18 months', CURRENT_DATE - INTERVAL '5 months', 'Import', 3, 3),
	('LOT-004','NL-004', CURRENT_DATE - INTERVAL '3 months', CURRENT_DATE + INTERVAL '9 months', CURRENT_DATE - INTERVAL '4 months', 'Local', 4, 4),
	('LOT-005','NL-005', CURRENT_DATE - INTERVAL '2 months', NULL, CURRENT_DATE - INTERVAL '3 months', 'Local', 5, 5),
	('LOT-006','NL-006', CURRENT_DATE - INTERVAL '7 months', CURRENT_DATE + INTERVAL '15 months', CURRENT_DATE - INTERVAL '8 months', 'Import', 6, 6),
	('LOT-007','NL-007', CURRENT_DATE - INTERVAL '4 months', CURRENT_DATE + INTERVAL '4 months', CURRENT_DATE - INTERVAL '5 months', 'Local', 7, 7),
	('LOT-008','NL-008', CURRENT_DATE - INTERVAL '2 months', CURRENT_DATE + INTERVAL '16 months', CURRENT_DATE - INTERVAL '2 months', 'Import', 8, 8),
	('LOT-009','NL-009', CURRENT_DATE - INTERVAL '10 months', CURRENT_DATE + INTERVAL '24 months', CURRENT_DATE - INTERVAL '11 months', 'Import', 9, 9),
	('LOT-010','NL-010', CURRENT_DATE - INTERVAL '1 month', CURRENT_DATE + INTERVAL '12 months', CURRENT_DATE - INTERVAL '2 months', 'Local', 10, 10),
	('LOT-011','NL-011', CURRENT_DATE - INTERVAL '8 months', CURRENT_DATE + INTERVAL '8 months', CURRENT_DATE - INTERVAL '9 months', 'Local', 11, 11),
	('LOT-012','NL-012', CURRENT_DATE - INTERVAL '7 months', NULL, CURRENT_DATE - INTERVAL '7 months', 'Local', 12, 12),
	('LOT-013','NL-013', CURRENT_DATE - INTERVAL '6 months', NULL, CURRENT_DATE - INTERVAL '6 months', 'Local', 13, 13),
	('LOT-014','NL-014', CURRENT_DATE - INTERVAL '3 months', CURRENT_DATE + INTERVAL '2 months', CURRENT_DATE - INTERVAL '4 months', 'Import', 14, 14),
	('LOT-015','NL-015', CURRENT_DATE - INTERVAL '2 months', CURRENT_DATE + INTERVAL '3 months', CURRENT_DATE - INTERVAL '2 months', 'Local', 15, 15),
	('LOT-016','NL-016', CURRENT_DATE - INTERVAL '1 month', CURRENT_DATE + INTERVAL '15 days', CURRENT_DATE - INTERVAL '1 month', 'Local', 16, 16),
	('LOT-017','NL-017', CURRENT_DATE - INTERVAL '10 days', CURRENT_DATE + INTERVAL '7 days', CURRENT_DATE - INTERVAL '15 days', 'Local', 17, 17),
	('LOT-018','NL-018', CURRENT_DATE - INTERVAL '4 months', CURRENT_DATE + INTERVAL '5 months', CURRENT_DATE - INTERVAL '4 months', 'Import', 18, 18),
	('LOT-019','NL-019', CURRENT_DATE - INTERVAL '6 months', CURRENT_DATE + INTERVAL '7 months', CURRENT_DATE - INTERVAL '6 months', 'Local', 19, 19),
	('LOT-020','NL-020', CURRENT_DATE - INTERVAL '3 days', CURRENT_DATE + INTERVAL '4 days', CURRENT_DATE - INTERVAL '10 days', 'Local', 20, 20);

-- ============================================================================
-- 4. STOCK (2 lots par produit = 40 lots)
-- ============================================================================
INSERT INTO stock (quantiter, date_dlc, date_dluo, Id_produit) VALUES
	-- Produit 1 - 2 lots
	(100, CURRENT_DATE + INTERVAL '6 months', NULL, 1),
	(150, CURRENT_DATE + INTERVAL '8 months', NULL, 1),
	-- Produit 2 - 2 lots
	(80, NULL, CURRENT_DATE + INTERVAL '12 months', 2),
	(120, NULL, CURRENT_DATE + INTERVAL '10 months', 2),
	-- Produit 3 - 2 lots
	(200, CURRENT_DATE + INTERVAL '18 months', NULL, 3),
	(250, CURRENT_DATE + INTERVAL '20 months', NULL, 3),
	-- Produit 4 - 2 lots
	(90, CURRENT_DATE + INTERVAL '9 months', NULL, 4),
	(110, CURRENT_DATE + INTERVAL '7 months', NULL, 4),
	-- Produit 5 - 2 lots
	(300, NULL, NULL, 5),
	(400, NULL, NULL, 5),
	-- Produit 6 - 2 lots
	(180, CURRENT_DATE + INTERVAL '15 months', NULL, 6),
	(220, CURRENT_DATE + INTERVAL '14 months', NULL, 6),
	-- Produit 7 - 2 lots
	(70, CURRENT_DATE + INTERVAL '4 months', NULL, 7),
	(90, CURRENT_DATE + INTERVAL '5 months', NULL, 7),
	-- Produit 8 - 2 lots
	(140, NULL, CURRENT_DATE + INTERVAL '18 months', 8),
	(160, NULL, CURRENT_DATE + INTERVAL '16 months', 8),
	-- Produit 9 - 2 lots
	(200, NULL, CURRENT_DATE + INTERVAL '24 months', 9),
	(250, NULL, CURRENT_DATE + INTERVAL '22 months', 9),
	-- Produit 10 - 2 lots
	(300, CURRENT_DATE + INTERVAL '12 months', NULL, 10),
	(350, CURRENT_DATE + INTERVAL '10 months', NULL, 10),
	-- Produit 11 - 2 lots
	(120, CURRENT_DATE + INTERVAL '8 months', NULL, 11),
	(140, CURRENT_DATE + INTERVAL '9 months', NULL, 11),
	-- Produit 12 - 2 lots
	(180, NULL, NULL, 12),
	(220, NULL, NULL, 12),
	-- Produit 13 - 2 lots
	(160, NULL, NULL, 13),
	(190, NULL, NULL, 13),
	-- Produit 14 - 2 lots
	(50, CURRENT_DATE + INTERVAL '2 months', NULL, 14),
	(60, CURRENT_DATE + INTERVAL '3 months', NULL, 14),
	-- Produit 15 - 2 lots
	(40, CURRENT_DATE + INTERVAL '1 month', NULL, 15),
	(45, CURRENT_DATE + INTERVAL '2 months', NULL, 15),
	-- Produit 16 - 2 lots
	(80, CURRENT_DATE + INTERVAL '10 days', NULL, 16),
	(90, CURRENT_DATE + INTERVAL '15 days', NULL, 16),
	-- Produit 17 - 2 lots
	(100, CURRENT_DATE + INTERVAL '5 days', NULL, 17),
	(110, CURRENT_DATE + INTERVAL '7 days', NULL, 17),
	-- Produit 18 - 2 lots
	(70, CURRENT_DATE + INTERVAL '4 months', NULL, 18),
	(80, CURRENT_DATE + INTERVAL '5 months', NULL, 18),
	-- Produit 19 - 2 lots
	(60, CURRENT_DATE + INTERVAL '6 months', NULL, 19),
	(75, CURRENT_DATE + INTERVAL '7 months', NULL, 19),
	-- Produit 20 - 2 lots
	(55, CURRENT_DATE + INTERVAL '3 days', NULL, 20),
	(65, CURRENT_DATE + INTERVAL '4 days', NULL, 20);

-- ============================================================================
-- 5. EMPLACEMENT STOCK
-- ============================================================================
INSERT INTO emplacement_stock (date_creation, Id_emplacement, Id_stock, Id_utilisateur)
SELECT 
	CURRENT_DATE,
	CASE 
		WHEN s.Id_stock <= 10 THEN 1
		WHEN s.Id_stock <= 20 THEN 2
		WHEN s.Id_stock <= 30 THEN 3
		ELSE 4
	END,
	s.Id_stock,
	3
FROM stock s;

-- ============================================================================
-- 6. MOUVEMENTS STOCK (entrees)
-- ============================================================================
INSERT INTO mvt_stock (quantiter, date_creation, Id_stock, Id_mvt_stock_type, Id_utilisateur) VALUES
	(50, CURRENT_DATE - INTERVAL '10 months', 1, 1, 3),
	(50, CURRENT_DATE - INTERVAL '8 months', 1, 1, 3),
	(60, CURRENT_DATE - INTERVAL '9 months', 2, 1, 3),
	(90, CURRENT_DATE - INTERVAL '7 months', 2, 1, 3),
	(40, CURRENT_DATE - INTERVAL '11 months', 3, 1, 3),
	(40, CURRENT_DATE - INTERVAL '6 months', 3, 1, 3),
	(70, CURRENT_DATE - INTERVAL '10 months', 4, 1, 3),
	(50, CURRENT_DATE - INTERVAL '5 months', 4, 1, 3),
	(100, CURRENT_DATE - INTERVAL '12 months', 5, 1, 3),
	(100, CURRENT_DATE - INTERVAL '4 months', 5, 1, 3);

-- MOUVEMENTS STOCK (sorties)
INSERT INTO mvt_stock (quantiter, date_creation, Id_stock, Id_mvt_stock_type, Id_utilisateur) VALUES
	(-20, CURRENT_DATE - INTERVAL '5 months', 1, 2, 7),
	(-30, CURRENT_DATE - INTERVAL '3 months', 1, 2, 7),
	(-15, CURRENT_DATE - INTERVAL '4 months', 2, 2, 7),
	(-25, CURRENT_DATE - INTERVAL '2 months', 2, 2, 7),
	(-10, CURRENT_DATE - INTERVAL '8 months', 3, 2, 7),
	(-20, CURRENT_DATE - INTERVAL '3 months', 3, 2, 7),
	(-30, CURRENT_DATE - INTERVAL '7 months', 4, 2, 7),
	(-15, CURRENT_DATE - INTERVAL '2 months', 4, 2, 7),
	(-50, CURRENT_DATE - INTERVAL '9 months', 5, 2, 7),
	(-80, CURRENT_DATE - INTERVAL '1 month', 5, 2, 7);

-- ============================================================================
-- 7. DEMANDES ACHAT (30 demandes)
-- ============================================================================
INSERT INTO demande_achat (date_creation, description, statut, id_urgence, Id_utilisateur) VALUES
	(CURRENT_DATE - INTERVAL '11 months', 'Demande de matières premières urgentes', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '10 months', 'Achat de produits alimentaires', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '10 months', 'Approvisionnement stock entrepôt', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '9 months', 'Commande urgente fournisseur principal', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '9 months', 'Achat articles pour vente', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '8 months', 'Demande très urgente stock critique', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '8 months', 'Renouvellement inventaire normal', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '7 months', 'Approvisionnement urgent dépôt', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '7 months', 'Achat matériel roulant', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '6 months', 'Demande très urgente rupture stock', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '6 months', 'Achat produits réguliers', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '5 months', 'Approvisionnement urgent nécessaire', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '5 months', 'Achats planifiés mensuels', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '4 months', 'Demande urgent clients importants', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '4 months', 'Stock normal renouvellement', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '3 months', 'Demande très urgente crisis mode', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '3 months', 'Achat routine fournitures', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '2 months', 'Approvisionnement urgent entrepôt', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '2 months', 'Achats prévus budget', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '1 month', 'Demande très urgente commande VIP', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '1 month', 'Stock mensuel normal', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '20 days', 'Approvisionnement urgent dépôt 2', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '15 days', 'Achat articles saisonniers', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '10 days', 'Demande très urgente promotion', 1, 3, 2),
	(CURRENT_DATE - INTERVAL '10 days', 'Renouvellement stock régulier', 0, 1, 2),
	(CURRENT_DATE - INTERVAL '5 days', 'Achat fournitures courantes', 0, 1, 2),
	(CURRENT_DATE - INTERVAL '5 days', 'Approvisionnement urgent express', 1, 2, 2),
	(CURRENT_DATE - INTERVAL '3 days', 'Stock articles divers', 1, 1, 2),
	(CURRENT_DATE - INTERVAL '2 days', 'Demande client urgent', 0, 2, 2),
	(CURRENT_DATE - INTERVAL '1 day', 'Achat routine approvisionnement', 0, 1, 2);

-- ============================================================================
-- 8. DEMANDES ACHAT FILLE (2-3 articles par demande)
-- ============================================================================
INSERT INTO demande_achat_fille (quantiter, Id_demande_achat, Id_arcticle) VALUES
	(100, 1, 1), (50, 1, 2),
	(80, 2, 3), (60, 2, 4), (40, 2, 5),
	(120, 3, 6), (90, 3, 7),
	(70, 4, 8), (110, 4, 9),
	(150, 5, 10), (80, 5, 11), (60, 5, 12),
	(90, 6, 13), (70, 6, 14),
	(100, 7, 15), (85, 7, 16),
	(65, 8, 17), (95, 8, 18),
	(110, 9, 19), (75, 9, 20), (55, 9, 1),
	(130, 10, 2), (90, 10, 3),
	(80, 11, 4), (60, 11, 5),
	(100, 12, 6), (70, 12, 7), (50, 12, 8),
	(120, 13, 9), (85, 13, 10),
	(95, 14, 11), (75, 14, 12),
	(110, 15, 13), (80, 15, 14), (60, 15, 15),
	(90, 16, 16), (70, 16, 17),
	(100, 17, 18), (85, 17, 19),
	(75, 18, 20), (95, 18, 1),
	(110, 19, 2), (80, 19, 3), (65, 19, 4),
	(120, 20, 5), (90, 20, 6),
	(85, 21, 7), (70, 21, 8),
	(100, 22, 9), (75, 22, 10), (55, 22, 11),
	(110, 23, 12), (85, 23, 13),
	(95, 24, 14), (75, 24, 15),
	(100, 25, 16), (80, 25, 17),
	(90, 26, 18), (70, 26, 19),
	(110, 27, 20), (85, 27, 1), (65, 27, 2),
	(120, 28, 3), (90, 28, 4),
	(85, 29, 5), (70, 29, 6),
	(100, 30, 7), (75, 30, 8);

-- ============================================================================
-- 9. BONS COMMANDE (sur demandes validees)
-- ============================================================================
INSERT INTO bon_commande (date_creation, montant, statut, Id_demande_achat, Id_fournisseur, Id_utilisateur) VALUES
	(CURRENT_DATE - INTERVAL '11 months' + INTERVAL '2 days', 3000000, 1, 1, 1, 2),
	(CURRENT_DATE - INTERVAL '10 months' + INTERVAL '1 day', 4200000, 1, 2, 2, 2),
	(CURRENT_DATE - INTERVAL '10 months' + INTERVAL '3 days', 3500000, 1, 3, 1, 2),
	(CURRENT_DATE - INTERVAL '9 months' + INTERVAL '2 days', 2800000, 1, 4, 3, 2),
	(CURRENT_DATE - INTERVAL '9 months' + INTERVAL '1 day', 4500000, 1, 5, 1, 2),
	(CURRENT_DATE - INTERVAL '8 months' + INTERVAL '3 days', 2900000, 1, 6, 2, 2),
	(CURRENT_DATE - INTERVAL '8 months' + INTERVAL '2 days', 3200000, 1, 7, 3, 2),
	(CURRENT_DATE - INTERVAL '7 months' + INTERVAL '1 day', 3700000, 1, 8, 1, 2),
	(CURRENT_DATE - INTERVAL '7 months' + INTERVAL '4 days', 4100000, 1, 9, 2, 2),
	(CURRENT_DATE - INTERVAL '6 months' + INTERVAL '2 days', 3400000, 1, 10, 3, 2),
	(CURRENT_DATE - INTERVAL '6 months' + INTERVAL '3 days', 2700000, 1, 11, 1, 2),
	(CURRENT_DATE - INTERVAL '5 months' + INTERVAL '1 day', 3800000, 1, 12, 2, 2),
	(CURRENT_DATE - INTERVAL '5 months' + INTERVAL '2 days', 3100000, 1, 13, 3, 2),
	(CURRENT_DATE - INTERVAL '4 months' + INTERVAL '3 days', 3300000, 1, 14, 1, 2),
	(CURRENT_DATE - INTERVAL '4 months' + INTERVAL '1 day', 3900000, 1, 15, 2, 2),
	(CURRENT_DATE - INTERVAL '3 months' + INTERVAL '2 days', 2900000, 1, 16, 3, 2),
	(CURRENT_DATE - INTERVAL '3 months' + INTERVAL '4 days', 3400000, 1, 17, 1, 2),
	(CURRENT_DATE - INTERVAL '2 months' + INTERVAL '1 day', 3600000, 1, 18, 2, 2),
	(CURRENT_DATE - INTERVAL '2 months' + INTERVAL '3 days', 4000000, 1, 19, 3, 2),
	(CURRENT_DATE - INTERVAL '1 month' + INTERVAL '2 days', 3200000, 1, 20, 1, 2),
	(CURRENT_DATE - INTERVAL '1 month' + INTERVAL '1 day', 2800000, 1, 21, 2, 2),
	(CURRENT_DATE - INTERVAL '18 days', 3500000, 1, 22, 3, 2),
	(CURRENT_DATE - INTERVAL '13 days', 3100000, 1, 23, 1, 2),
	(CURRENT_DATE - INTERVAL '8 days', 3300000, 1, 24, 2, 2),
	(CURRENT_DATE - INTERVAL '3 days', 3700000, 1, 27, 3, 2),
	(CURRENT_DATE - INTERVAL '1 day', 4100000, 1, 28, 1, 2);

-- ============================================================================
-- 10. BONS RECEPTION
-- ============================================================================
INSERT INTO bon_reception (date_creation, statut, Id_bon_commande, Id_utilisateur) VALUES
	(CURRENT_DATE - INTERVAL '11 months' + INTERVAL '7 days', 'VALIDE', 1, 2),
	(CURRENT_DATE - INTERVAL '10 months' + INTERVAL '6 days', 'VALIDE', 2, 2),
	(CURRENT_DATE - INTERVAL '10 months' + INTERVAL '8 days', 'VALIDE', 3, 2),
	(CURRENT_DATE - INTERVAL '9 months' + INTERVAL '7 days', 'VALIDE', 4, 2),
	(CURRENT_DATE - INTERVAL '9 months' + INTERVAL '6 days', 'VALIDE', 5, 2),
	(CURRENT_DATE - INTERVAL '8 months' + INTERVAL '8 days', 'VALIDE', 6, 2),
	(CURRENT_DATE - INTERVAL '8 months' + INTERVAL '7 days', 'VALIDE', 7, 2),
	(CURRENT_DATE - INTERVAL '7 months' + INTERVAL '6 days', 'VALIDE', 8, 2),
	(CURRENT_DATE - INTERVAL '7 months' + INTERVAL '9 days', 'VALIDE', 9, 2),
	(CURRENT_DATE - INTERVAL '6 months' + INTERVAL '7 days', 'VALIDE', 10, 2),
	(CURRENT_DATE - INTERVAL '6 months' + INTERVAL '8 days', 'VALIDE', 11, 2),
	(CURRENT_DATE - INTERVAL '5 months' + INTERVAL '6 days', 'VALIDE', 12, 2),
	(CURRENT_DATE - INTERVAL '5 months' + INTERVAL '7 days', 'VALIDE', 13, 2),
	(CURRENT_DATE - INTERVAL '4 months' + INTERVAL '8 days', 'VALIDE', 14, 2),
	(CURRENT_DATE - INTERVAL '4 months' + INTERVAL '6 days', 'VALIDE', 15, 2),
	(CURRENT_DATE - INTERVAL '3 months' + INTERVAL '7 days', 'VALIDE', 16, 2),
	(CURRENT_DATE - INTERVAL '3 months' + INTERVAL '9 days', 'VALIDE', 17, 2),
	(CURRENT_DATE - INTERVAL '2 months' + INTERVAL '6 days', 'VALIDE', 18, 2),
	(CURRENT_DATE - INTERVAL '2 months' + INTERVAL '8 days', 'VALIDE', 19, 2),
	(CURRENT_DATE - INTERVAL '1 month' + INTERVAL '7 days', 'VALIDE', 20, 2),
	(CURRENT_DATE - INTERVAL '1 month' + INTERVAL '6 days', 'VALIDE', 21, 2),
	(CURRENT_DATE - INTERVAL '13 days', 'VALIDE', 22, 2),
	(CURRENT_DATE - INTERVAL '8 days', 'VALIDE', 23, 2),
	(CURRENT_DATE - INTERVAL '3 days', 'VALIDE', 24, 2);

-- ============================================================================
-- 10bis. CLIENTS (10 clients for invoices)
-- ============================================================================
INSERT INTO client (nom, prenom, telephone) VALUES
	('Restaurant Le Gourmet', '', '0341000001'),
	('Hotel Plazza', '', '0341000002'),
	('Supermarket Express', '', '0341000003'),
	('Epicerie Centrale', '', '0341000004'),
	('Cafe Moderne', '', '0341000005'),
	('Boulangerie Artisan', '', '0341000006'),
	('Pizzeria Milano', '', '0341000007'),
	('Marche Central', '', '0341000008'),
	('Shop Convenience', '', '0341000009'),
	('Magasin General', '', '0341000010');

-- ============================================================================
-- 11. FACTURES PROFORMA (50 factures clients)
-- ============================================================================
INSERT INTO facture_proforma (date_creation, nom_client, Id_client, Id_utilisateur) VALUES
	(CURRENT_DATE - INTERVAL '11 months', 'Client 1', 1, 5),
	(CURRENT_DATE - INTERVAL '11 months', 'Client 2', 2, 5),
	(CURRENT_DATE - INTERVAL '10 months', 'Client 3', 3, 5),
	(CURRENT_DATE - INTERVAL '10 months', 'Client 4', 4, 5),
	(CURRENT_DATE - INTERVAL '10 months', 'Client 5', 5, 5),
	(CURRENT_DATE - INTERVAL '9 months', 'Client 6', 6, 5),
	(CURRENT_DATE - INTERVAL '9 months', 'Client 7', 7, 5),
	(CURRENT_DATE - INTERVAL '9 months', 'Client 8', 8, 5),
	(CURRENT_DATE - INTERVAL '8 months', 'Client 9', 9, 5),
	(CURRENT_DATE - INTERVAL '8 months', 'Client 10', 10, 5),
	(CURRENT_DATE - INTERVAL '8 months', 'Client 1', 1, 5),
	(CURRENT_DATE - INTERVAL '7 months', 'Client 2', 2, 5),
	(CURRENT_DATE - INTERVAL '7 months', 'Client 3', 3, 5),
	(CURRENT_DATE - INTERVAL '7 months', 'Client 4', 4, 5),
	(CURRENT_DATE - INTERVAL '6 months', 'Client 5', 5, 5),
	(CURRENT_DATE - INTERVAL '6 months', 'Client 6', 6, 5),
	(CURRENT_DATE - INTERVAL '6 months', 'Client 7', 7, 5),
	(CURRENT_DATE - INTERVAL '5 months', 'Client 8', 8, 5),
	(CURRENT_DATE - INTERVAL '5 months', 'Client 9', 9, 5),
	(CURRENT_DATE - INTERVAL '5 months', 'Client 10', 10, 5),
	(CURRENT_DATE - INTERVAL '4 months', 'Client 1', 1, 5),
	(CURRENT_DATE - INTERVAL '4 months', 'Client 2', 2, 5),
	(CURRENT_DATE - INTERVAL '4 months', 'Client 3', 3, 5),
	(CURRENT_DATE - INTERVAL '3 months', 'Client 4', 4, 5),
	(CURRENT_DATE - INTERVAL '3 months', 'Client 5', 5, 5),
	(CURRENT_DATE - INTERVAL '3 months', 'Client 6', 6, 5),
	(CURRENT_DATE - INTERVAL '2 months', 'Client 7', 7, 5),
	(CURRENT_DATE - INTERVAL '2 months', 'Client 8', 8, 5),
	(CURRENT_DATE - INTERVAL '2 months', 'Client 9', 9, 5),
	(CURRENT_DATE - INTERVAL '1 month', 'Client 10', 10, 5),
	(CURRENT_DATE - INTERVAL '1 month', 'Client 1', 1, 5),
	(CURRENT_DATE - INTERVAL '1 month', 'Client 2', 2, 5),
	(CURRENT_DATE - INTERVAL '20 days', 'Client 3', 3, 5),
	(CURRENT_DATE - INTERVAL '20 days', 'Client 4', 4, 5),
	(CURRENT_DATE - INTERVAL '15 days', 'Client 5', 5, 5),
	(CURRENT_DATE - INTERVAL '15 days', 'Client 6', 6, 5),
	(CURRENT_DATE - INTERVAL '10 days', 'Client 7', 7, 5),
	(CURRENT_DATE - INTERVAL '10 days', 'Client 8', 8, 5),
	(CURRENT_DATE - INTERVAL '5 days', 'Client 9', 9, 5),
	(CURRENT_DATE - INTERVAL '5 days', 'Client 10', 10, 5),
	(CURRENT_DATE - INTERVAL '3 days', 'Client 1', 1, 5),
	(CURRENT_DATE - INTERVAL '3 days', 'Client 2', 2, 5),
	(CURRENT_DATE - INTERVAL '2 days', 'Client 3', 3, 5),
	(CURRENT_DATE - INTERVAL '2 days', 'Client 4', 4, 5),
	(CURRENT_DATE - INTERVAL '1 day', 'Client 5', 5, 5),
	(CURRENT_DATE - INTERVAL '1 day', 'Client 6', 6, 5),
	(CURRENT_DATE, 'Client 7', 7, 5),
	(CURRENT_DATE, 'Client 8', 8, 5),
	(CURRENT_DATE, 'Client 9', 9, 5),
	(CURRENT_DATE, 'Client 10', 10, 5);

-- ============================================================================
-- 12. FACTURES PROFORMA FILLE (2-4 produits par facture)
-- ============================================================================
INSERT INTO facture_proforma_fille (quantite, prix_unitaire, Id_facture_proforma, Id_produit) VALUES
	(5, 47000, 1, 1), (3, 19000, 1, 2),
	(4, 78000, 2, 3), (2, 37000, 2, 4), (10, 1600, 2, 5),
	(8, 2600, 3, 6), (2, 12500, 3, 7),
	(3, 8400, 4, 8), (5, 5200, 4, 9),
	(10, 3700, 5, 10), (8, 4700, 5, 11), (6, 6300, 5, 12),
	(7, 7300, 6, 13), (4, 9400, 6, 14),
	(3, 15700, 7, 15), (6, 5200, 7, 16),
	(4, 12500, 8, 17), (5, 18800, 8, 18),
	(3, 26000, 9, 19), (4, 20800, 9, 20), (6, 47000, 9, 1),
	(8, 19000, 10, 2), (5, 78000, 10, 3),
	(6, 37000, 11, 4), (12, 1600, 11, 5),
	(9, 2600, 12, 6), (3, 12500, 12, 7), (4, 8400, 12, 8),
	(6, 5200, 13, 9), (8, 3700, 13, 10),
	(7, 4700, 14, 11), (5, 6300, 14, 12),
	(8, 7300, 15, 13), (4, 9400, 15, 14), (3, 15700, 15, 15),
	(7, 5200, 16, 16), (5, 12500, 16, 17),
	(4, 18800, 17, 18), (6, 26000, 17, 19),
	(3, 20800, 18, 20), (7, 47000, 18, 1),
	(5, 19000, 19, 2), (4, 78000, 19, 3), (8, 37000, 19, 4),
	(10, 1600, 20, 5), (9, 2600, 20, 6),
	(6, 12500, 21, 7), (4, 8400, 21, 8),
	(7, 5200, 22, 9), (5, 3700, 22, 10), (8, 4700, 22, 11),
	(6, 6300, 23, 12), (7, 7300, 23, 13),
	(4, 9400, 24, 14), (3, 15700, 24, 15),
	(6, 5200, 25, 16), (5, 12500, 25, 17),
	(4, 18800, 26, 18), (7, 26000, 26, 19),
	(5, 20800, 27, 20), (6, 47000, 27, 1), (8, 19000, 27, 2),
	(4, 78000, 28, 3), (9, 37000, 28, 4),
	(7, 1600, 29, 5), (5, 2600, 29, 6),
	(6, 12500, 30, 7), (4, 8400, 30, 8),
	(5, 5200, 31, 9), (7, 3700, 31, 10),
	(6, 4700, 32, 11), (8, 6300, 32, 12),
	(4, 7300, 33, 13), (5, 9400, 33, 14),
	(3, 15700, 34, 15), (6, 5200, 34, 16),
	(7, 12500, 35, 17), (4, 18800, 35, 18),
	(5, 26000, 36, 19), (6, 20800, 36, 20),
	(8, 47000, 37, 1), (4, 19000, 37, 2),
	(5, 78000, 38, 3), (7, 37000, 38, 4),
	(9, 1600, 39, 5), (6, 2600, 39, 6),
	(4, 12500, 40, 7), (5, 8400, 40, 8),
	(7, 5200, 41, 9), (6, 3700, 41, 10),
	(8, 4700, 42, 11), (4, 6300, 42, 12),
	(5, 7300, 43, 13), (6, 9400, 43, 14),
	(3, 15700, 44, 15), (7, 5200, 44, 16),
	(5, 12500, 45, 17), (4, 18800, 45, 18),
	(6, 26000, 46, 19), (7, 20800, 46, 20),
	(4, 47000, 47, 1), (5, 19000, 47, 2),
	(6, 78000, 48, 3), (8, 37000, 48, 4),
	(7, 1600, 49, 5), (5, 2600, 49, 6),
	(4, 12500, 50, 7), (6, 8400, 50, 8);

-- ============================================================================
-- 13. MOUVEMENTS CAISSE (encaissements clients)
-- ============================================================================
INSERT INTO mouvement_caisse (montant, date_creation, Id_type_mouvement_caisse, Id_caisse)
SELECT 
	(SELECT COALESCE(SUM(quantite * prix_unitaire), 0) FROM facture_proforma_fille WHERE Id_facture_proforma = fp.Id_facture_proforma),
	fp.date_creation + INTERVAL '10 days',
	1,
	1
FROM facture_proforma fp
WHERE fp.Id_facture_proforma <= 45;  -- 45 sur 50 = 90%

-- ============================================================================
-- 14. CAMPAGNES INVENTAIRE
-- ============================================================================
INSERT INTO campagne_inventaire (description, date_debut, date_fin, Id_statut_campagne, Id_utilisateur) VALUES
	('Inventaire Trimestriel T1', CURRENT_DATE - INTERVAL '9 months', CURRENT_DATE - INTERVAL '9 months' + INTERVAL '5 days', 2, 4),
	('Inventaire Trimestriel T2', CURRENT_DATE - INTERVAL '6 months', CURRENT_DATE - INTERVAL '6 months' + INTERVAL '5 days', 2, 4),
	('Inventaire Trimestriel T3', CURRENT_DATE - INTERVAL '3 months', CURRENT_DATE - INTERVAL '3 months' + INTERVAL '5 days', 2, 4),
	('Inventaire en cours', CURRENT_DATE - INTERVAL '5 days', NULL, 1, 4);

-- ============================================================================
-- 15. COMPTAGES (50% des stocks comptés)
-- ============================================================================
INSERT INTO comptage_inventaire (quantite_systeme, quantite_reelle, date_saisie, Id_campagne_inventaire, Id_stock, Id_utilisateur) VALUES
	-- Campagne 1
	(100, 98, CURRENT_DATE - INTERVAL '9 months', 1, 1, 7),
	(150, 152, CURRENT_DATE - INTERVAL '9 months', 1, 2, 7),
	(80, 75, CURRENT_DATE - INTERVAL '9 months', 1, 3, 7),
	(120, 121, CURRENT_DATE - INTERVAL '9 months', 1, 4, 7),
	(200, 195, CURRENT_DATE - INTERVAL '9 months', 1, 5, 7),
	(250, 255, CURRENT_DATE - INTERVAL '9 months', 1, 6, 7),
	(90, 88, CURRENT_DATE - INTERVAL '9 months', 1, 7, 7),
	(110, 113, CURRENT_DATE - INTERVAL '9 months', 1, 8, 7),
	(300, 298, CURRENT_DATE - INTERVAL '9 months', 1, 9, 7),
	(400, 405, CURRENT_DATE - INTERVAL '9 months', 1, 10, 7),
	-- Campagne 2
	(180, 178, CURRENT_DATE - INTERVAL '6 months', 2, 11, 7),
	(220, 222, CURRENT_DATE - INTERVAL '6 months', 2, 12, 7),
	(70, 68, CURRENT_DATE - INTERVAL '6 months', 2, 13, 7),
	(90, 92, CURRENT_DATE - INTERVAL '6 months', 2, 14, 7),
	(140, 138, CURRENT_DATE - INTERVAL '6 months', 2, 15, 7),
	(160, 162, CURRENT_DATE - INTERVAL '6 months', 2, 16, 7),
	(200, 198, CURRENT_DATE - INTERVAL '6 months', 2, 17, 7),
	(250, 253, CURRENT_DATE - INTERVAL '6 months', 2, 18, 7),
	(300, 297, CURRENT_DATE - INTERVAL '6 months', 2, 19, 7),
	(350, 352, CURRENT_DATE - INTERVAL '6 months', 2, 20, 7);

-- ============================================================================
-- 16. ECARTS INVENTAIRE
-- ============================================================================
INSERT INTO ecart_inventaire (ecart, valeur_ecart, Id_comptage_inventaire, Id_statut_ecart)
SELECT 
	(cpt.quantite_reelle - cpt.quantite_systeme),
	((cpt.quantite_reelle - cpt.quantite_systeme) * p.prix)::NUMERIC(15,2),
	cpt.Id_comptage_inventaire,
	CASE 
		WHEN ABS(cpt.quantite_reelle - cpt.quantite_systeme) <= 2 THEN 3
		ELSE 2
	END
FROM comptage_inventaire cpt
JOIN stock s ON cpt.Id_stock = s.Id_stock
JOIN produit p ON s.Id_produit = p.Id_produit
WHERE cpt.quantite_reelle != cpt.quantite_systeme;

-- ============================================================================
-- 17. AJUSTEMENTS
-- ============================================================================
INSERT INTO ajustement_stock (ancienne_quantite, nouvelle_quantite, raison, date_proposition, date_validation, Id_ecart_inventaire, Id_statut_ajustement, Id_propose_par, Id_valide_par)
SELECT 
	cpt.quantite_systeme,
	cpt.quantite_reelle,
	'Ajustement suite inventaire',
	ci.date_fin,
	ci.date_fin + INTERVAL '1 day',
	ei.Id_ecart_inventaire,
	2,
	4,
	3
FROM ecart_inventaire ei
JOIN comptage_inventaire cpt ON ei.Id_comptage_inventaire = cpt.Id_comptage_inventaire
JOIN campagne_inventaire ci ON cpt.Id_campagne_inventaire = ci.Id_campagne_inventaire
WHERE ABS(ei.ecart) > 3 
  AND ci.Id_statut_campagne = 2;

-- Ensure reception status matches expected value used by KPI queries
UPDATE bon_reception SET statut = 'VALIDÉ' WHERE statut = 'VALIDE';

-- Seed some supplier invoices (facture_fournisseur) to create litiges test data
-- (use existing bon_commande ids; set est_valide = false for litiges and differing montant)
INSERT INTO facture_fournisseur (date_creation, montant, est_valide, Id_bon_commande) VALUES
	(CURRENT_DATE - INTERVAL '3 months', 3500000, false, 3),
	(CURRENT_DATE - INTERVAL '2 months', 2800000, false, 1),
	(CURRENT_DATE - INTERVAL '1 month', 4000000, false, 26);

UPDATE bon_reception SET statut = 'CONFORME' WHERE statut ILIKE '%valide%' OR statut ILIKE 'valid%';

UPDATE bon_reception SET statut = 'CONFORME' WHERE statut IS NOT NULL;

INSERT INTO fournisseur_article_prix (date_creation, montant, est_actif, Id_fournisseur, Id_arcticle) VALUES
  (CURRENT_DATE - INTERVAL '2 months', 15000, true, 1, 1),
  (CURRENT_DATE - INTERVAL '1 month', 16000, true, 1, 1),
  (CURRENT_DATE - INTERVAL '2 months', 14000, true, 2, 2),
  (CURRENT_DATE - INTERVAL '1 month', 14500, true, 2, 2),
  (CURRENT_DATE - INTERVAL '2 months', 20000, true, 3, 3),
  (CURRENT_DATE - INTERVAL '1 month', 19500, true, 3, 3);


COMMIT;

-- ============================================================================
-- FIN DU SCRIPT - DONNEES SIMPLES ET FIABLES
-- Statistiques:
-- - 20 produits
-- - 20 articles
-- - 40 lots stock
-- - 30 demandes achat
-- - 26 bons commande
-- - 24 bons reception
-- - 50 factures clients
-- - ~120 lignes factures
-- - 45 paiements
-- - 4 campagnes inventaire
-- - 20 comptages
-- - ~15 ecarts
-- - ~8 ajustements
-- Total: ~400 enregistrements
-- ============================================================================
