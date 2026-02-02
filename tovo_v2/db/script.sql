-- Connect to the postgres maintenance DB, drop/create the application DB, then connect
\c postgres
DROP DATABASE IF EXISTS gestion_stock;

CREATE DATABASE gestion_stock;
\c gestion_stock

CREATE TABLE utilisateur(
   Id_utilisateur SERIAL,
   nom VARCHAR(150),
   email VARCHAR(150),
   mot_de_passe VARCHAR(50),
   est_actif BOOLEAN,
   PRIMARY KEY(Id_utilisateur)
);

CREATE TABLE role(
   Id_role SERIAL,
   libelle VARCHAR(50),
   valeur INTEGER,
   PRIMARY KEY(Id_role)
);

CREATE TABLE urgence_demande(
   Id_urgence SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_urgence)
);

CREATE TABLE utilisateur_role(
   Id_utilisateur_role SERIAL,
   date_creation DATE,
   Id_utilisateur INTEGER NOT NULL,
   Id_role INTEGER NOT NULL,
   PRIMARY KEY(Id_utilisateur_role),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_role) REFERENCES role(Id_role)
);

CREATE TABLE role_droit(
   Id_role_droit SERIAL,
   table_name VARCHAR(150),
   action VARCHAR(50),
   date_creation DATE,
   est_actif BOOLEAN,
   Id_role INTEGER NOT NULL,
   PRIMARY KEY(Id_role_droit),
   FOREIGN KEY(Id_role) REFERENCES role(Id_role)
);

CREATE TABLE demande_achat(
   Id_demande_achat SERIAL,
   date_creation DATE,
   description VARCHAR(500),
   statut INTEGER,
   Id_utilisateur INTEGER NOT NULL,
   Id_urgence INTEGER,
   PRIMARY KEY(Id_demande_achat),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_urgence) REFERENCES urgence_demande(Id_urgence)
);

ALTER TABLE demande_achat ADD COLUMN IF NOT EXISTS Id_urgence INTEGER REFERENCES urgence_demande(Id_urgence);

CREATE TABLE demande_achat_historique(
   Id_demande_achat_historique SERIAL,
   date_creation DATE,
   statut INTEGER,
   description VARCHAR(50),
   Id_utilisateur INTEGER NOT NULL,
   Id_demande_achat INTEGER NOT NULL,
   PRIMARY KEY(Id_demande_achat_historique),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_demande_achat) REFERENCES demande_achat(Id_demande_achat)
);

CREATE TABLE mvt_stock_type(
   Id_mvt_stock_type SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_mvt_stock_type)
);

CREATE TABLE unite(
   Id_unite SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_unite)
);

CREATE TABLE fournisseur(
   Id_fournisseur SERIAL,
   libelle VARCHAR(150),
   PRIMARY KEY(Id_fournisseur)
);

CREATE TABLE client(
   Id_client SERIAL,
   nom VARCHAR(150),
   prenom VARCHAR(150),
   telephone VARCHAR(50),
   PRIMARY KEY(Id_client)
);

CREATE TABLE caisse(
   Id_caisse SERIAL,
   code VARCHAR(50),
   est_actif BOOLEAN,
   date_creation DATE,
   PRIMARY KEY(Id_caisse)
);

CREATE TABLE mode_payement(
   Id_mode_payement SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_mode_payement)
);

CREATE TABLE type_mouvement_caisse(
   Id_type_mouvement_caisse SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_type_mouvement_caisse)
);

CREATE TABLE arcticle(
   Id_arcticle SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_arcticle)
);

CREATE TABLE fournisseur_article_prix(
   Id_fournisseur_article_prix SERIAL,
   montant NUMERIC(15,2),
   date_creation DATE,
   est_actif BOOLEAN,
   Id_arcticle INTEGER NOT NULL,
   Id_fournisseur INTEGER NOT NULL,
   PRIMARY KEY(Id_fournisseur_article_prix),
   FOREIGN KEY(Id_arcticle) REFERENCES arcticle(Id_arcticle),
   FOREIGN KEY(Id_fournisseur) REFERENCES fournisseur(Id_fournisseur)
);

CREATE TABLE site(
   Id_site SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_site)
);

CREATE TABLE depot(
   Id_depot SERIAL,
   nom VARCHAR(50),
   Id_site INTEGER NOT NULL,
   PRIMARY KEY(Id_depot),
   FOREIGN KEY(Id_site) REFERENCES site(Id_site)
);

CREATE TABLE emplacement(
   Id_emplacement SERIAL,
   code VARCHAR(50),
   est_actif BOOLEAN,
   Id_depot INTEGER NOT NULL,
   PRIMARY KEY(Id_emplacement),
   FOREIGN KEY(Id_depot) REFERENCES depot(Id_depot)
);

CREATE TABLE produit(
   Id_produit SERIAL,
   code VARCHAR(50),
   libelle VARCHAR(50),
   est_actif BOOLEAN,
   prix NUMERIC(15,2),
   seuil_alerte INTEGER,
   seuil_critique INTEGER,
   gestion_lot BOOLEAN DEFAULT false,
   gestion_dlc BOOLEAN DEFAULT false,
   methode_sortie VARCHAR(10) DEFAULT 'FIFO',
   delai_alerte_dlc INTEGER DEFAULT 30,
   Id_unite INTEGER NOT NULL,
   PRIMARY KEY(Id_produit),
   UNIQUE(code),
   FOREIGN KEY(Id_unite) REFERENCES unite(Id_unite)
);

-- ============================================================================
-- TABLE LOT (Gestion des lots de produits)
-- ============================================================================
CREATE TABLE lot(
   Id_lot SERIAL,
   code_lot VARCHAR(50) UNIQUE,
   numero_lot_fournisseur VARCHAR(100),
   date_creation DATE,
   date_reception DATE,
   date_dlc DATE,
   origine VARCHAR(100),
   est_bloque BOOLEAN DEFAULT false,
   Id_produit INTEGER NOT NULL,
   Id_fournisseur INTEGER,
   Id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(Id_lot),
   FOREIGN KEY(Id_produit) REFERENCES produit(Id_produit),
   FOREIGN KEY(Id_fournisseur) REFERENCES fournisseur(Id_fournisseur),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur)
);

CREATE TABLE stock(
   Id_stock SERIAL,
   code_lot VARCHAR(50),
   date_dlc DATE,
   date_dluo DATE,
   quantiter INTEGER,
   quantite_reservee INTEGER DEFAULT 0,
   prix_unitaire NUMERIC(15,4),
   valeur_stock NUMERIC(15,2),
   statut VARCHAR(20) DEFAULT 'DISPONIBLE',
   date_creation TIMESTAMP,
   date_modification TIMESTAMP,
   Id_produit INTEGER NOT NULL,
   Id_emplacement INTEGER,
   Id_lot INTEGER,
   PRIMARY KEY(Id_stock),
   FOREIGN KEY(Id_produit) REFERENCES produit(Id_produit),
   FOREIGN KEY(Id_emplacement) REFERENCES emplacement(Id_emplacement),
   FOREIGN KEY(Id_lot) REFERENCES lot(Id_lot)
);

CREATE TABLE mvt_stock(
   Id_mvt_stock SERIAL,
   reference VARCHAR(50),
   quantiter INTEGER,
   date_creation DATE,
   date_heure_creation TIMESTAMP,
   motif VARCHAR(255),
   document_reference VARCHAR(100),
   prix_unitaire NUMERIC(15,4),
   valeur_mouvement NUMERIC(15,2),
   methode_sortie VARCHAR(10),
   type_valeur_sortie VARCHAR(15),
   Id_mvt_stock_type INTEGER NOT NULL,
   Id_stock INTEGER NOT NULL,
   Id_utilisateur INTEGER NOT NULL,
   Id_emplacement_source INTEGER,
   Id_emplacement_destination INTEGER,
   PRIMARY KEY(Id_mvt_stock),
   FOREIGN KEY(Id_mvt_stock_type) REFERENCES mvt_stock_type(Id_mvt_stock_type),
   FOREIGN KEY(Id_stock) REFERENCES stock(Id_stock),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_emplacement_source) REFERENCES emplacement(Id_emplacement),
   FOREIGN KEY(Id_emplacement_destination) REFERENCES emplacement(Id_emplacement)
);

CREATE TABLE emplacement_stock(
   Id_emplacement_stock SERIAL,
   date_creation DATE,
   Id_utilisateur INTEGER NOT NULL,
   Id_emplacement INTEGER NOT NULL,
   Id_stock INTEGER NOT NULL,
   PRIMARY KEY(Id_emplacement_stock),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_emplacement) REFERENCES emplacement(Id_emplacement),
   FOREIGN KEY(Id_stock) REFERENCES stock(Id_stock)
);

CREATE TABLE bon_commande(
   Id_bon_commande SERIAL,
   date_creation DATE,
   statut INTEGER,
   montant NUMERIC(15,2),
   Id_demande_achat INTEGER NOT NULL,
   Id_fournisseur INTEGER,  
   Id_utilisateur INTEGER NOT NULL,
   Id_bon_commande_parent INTEGER,
   PRIMARY KEY(Id_bon_commande),
   FOREIGN KEY(Id_demande_achat) REFERENCES demande_achat(Id_demande_achat),
   FOREIGN KEY(Id_fournisseur) REFERENCES fournisseur(Id_fournisseur),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_bon_commande_parent) REFERENCES bon_commande(Id_bon_commande)
);

CREATE TABLE bon_commande_historique(
   Id_bon_commande_historique SERIAL,
   date_creation DATE,
   statut INTEGER,
   Id_utilisateur INTEGER NOT NULL,
   Id_bon_commande INTEGER NOT NULL,
   PRIMARY KEY(Id_bon_commande_historique),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_bon_commande) REFERENCES bon_commande(Id_bon_commande)
);

ALTER TABLE bon_commande ADD COLUMN IF NOT EXISTS Id_bon_commande_parent INTEGER REFERENCES bon_commande(Id_bon_commande);

CREATE TABLE facture_proforma(
   Id_facture_proforma SERIAL,
   date_creation DATE,
   nom_client VARCHAR(150),
   Id_client INTEGER NOT NULL,
   Id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(Id_facture_proforma),
   FOREIGN KEY(Id_client) REFERENCES client(Id_client),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur)
);

CREATE TABLE facture_proforma_fille(
   Id_facture_proforma_fille SERIAL,
   quantite INTEGER,
   prix_unitaire NUMERIC(15,2),
   Id_produit INTEGER NOT NULL,
   Id_facture_proforma INTEGER NOT NULL,
   PRIMARY KEY(Id_facture_proforma_fille),
   FOREIGN KEY(Id_produit) REFERENCES produit(Id_produit),
   FOREIGN KEY(Id_facture_proforma) REFERENCES facture_proforma(Id_facture_proforma)
);

CREATE TABLE reservation_stock(
   Id_reservation_stock SERIAL,
   date_creation DATE,
   est_actif BOOLEAN,
   Id_facture_proforma INTEGER NOT NULL,
   Id_mvt_stock INTEGER NOT NULL,
   PRIMARY KEY(Id_reservation_stock),
   FOREIGN KEY(Id_facture_proforma) REFERENCES facture_proforma(Id_facture_proforma),
   FOREIGN KEY(Id_mvt_stock) REFERENCES mvt_stock(Id_mvt_stock)
);

CREATE TABLE demande_achat_fille(
   Id_demande_achat_fille SERIAL,
   quantiter INTEGER,
   Id_arcticle INTEGER NOT NULL,
   Id_demande_achat INTEGER NOT NULL,
   PRIMARY KEY(Id_demande_achat_fille),
   FOREIGN KEY(Id_arcticle) REFERENCES arcticle(Id_arcticle),
   FOREIGN KEY(Id_demande_achat) REFERENCES demande_achat(Id_demande_achat)
);

CREATE TABLE bon_commande_client(
   Id_bon_commande_client SERIAL,
   date_creation DATE,
   statut INTEGER,
   Id_facture_proforma INTEGER NOT NULL,
   PRIMARY KEY(Id_bon_commande_client),
   FOREIGN KEY(Id_facture_proforma) REFERENCES facture_proforma(Id_facture_proforma)
);

CREATE TABLE mouvement_caisse(
   Id_mouvement_caisse SERIAL,
   montant NUMERIC(15,2),
   date_creation DATE,
   Id_type_mouvement_caisse INTEGER NOT NULL,
   Id_caisse INTEGER NOT NULL,
   PRIMARY KEY(Id_mouvement_caisse),
   FOREIGN KEY(Id_type_mouvement_caisse) REFERENCES type_mouvement_caisse(Id_type_mouvement_caisse),
   FOREIGN KEY(Id_caisse) REFERENCES caisse(Id_caisse)
);

CREATE TABLE facture_payement(
   Id_facture_payement SERIAL,
   date_creation DATE,
   statut INTEGER,
   Id_mouvement_caisse INTEGER NOT NULL,
   Id_facture_proforma INTEGER NOT NULL,
   PRIMARY KEY(Id_facture_payement),
   FOREIGN KEY(Id_mouvement_caisse) REFERENCES mouvement_caisse(Id_mouvement_caisse),
   FOREIGN KEY(Id_facture_proforma) REFERENCES facture_proforma(Id_facture_proforma)
);

CREATE TABLE facture_payement_fille(
   Id_facture_payement_fille SERIAL,
   montant NUMERIC(15,2),
   date_creation DATE,
   Id_mode_payement INTEGER NOT NULL,
   PRIMARY KEY(Id_facture_payement_fille),
   FOREIGN KEY(Id_mode_payement) REFERENCES mode_payement(Id_mode_payement)
);

CREATE TABLE bon_reception(
   Id_bon_de_reception SERIAL,
   date_creation DATE,
   statut VARCHAR(50),
   Id_bon_commande INTEGER NOT NULL,
   Id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(Id_bon_de_reception),
   FOREIGN KEY(Id_bon_commande) REFERENCES bon_commande(Id_bon_commande),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur)
);

CREATE TABLE bon_reception_detail(
   Id_bon_reception_detail SERIAL,
   quantiter INTEGER,
   Id_arcticle INTEGER NOT NULL,
   Id_bon_de_reception INTEGER NOT NULL,
   PRIMARY KEY(Id_bon_reception_detail),
   FOREIGN KEY(Id_arcticle) REFERENCES arcticle(Id_arcticle),
   FOREIGN KEY(Id_bon_de_reception) REFERENCES bon_reception(Id_bon_de_reception)
);

CREATE TABLE facture_fournisseur(
   Id_facture_fournisseur SERIAL,
   montant NUMERIC(15,2),
   date_creation DATE,
   est_valide BOOLEAN,
   Id_mouvement_caisse INTEGER,
   Id_bon_commande INTEGER NOT NULL,
   PRIMARY KEY(Id_facture_fournisseur),
   FOREIGN KEY(Id_mouvement_caisse) REFERENCES mouvement_caisse(Id_mouvement_caisse),
   FOREIGN KEY(Id_bon_commande) REFERENCES bon_commande(Id_bon_commande)
);

CREATE TABLE Asso_32(
   Id_facture_payement INTEGER,
   Id_facture_payement_fille INTEGER,
   PRIMARY KEY(Id_facture_payement, Id_facture_payement_fille),
   FOREIGN KEY(Id_facture_payement) REFERENCES facture_payement(Id_facture_payement),
   FOREIGN KEY(Id_facture_payement_fille) REFERENCES facture_payement_fille(Id_facture_payement_fille)
);

-- ============================================================================
-- TABLES POUR LE MODULE INVENTAIRE
-- ============================================================================

-- Table des statuts de campagne d'inventaire
CREATE TABLE statut_campagne(
   Id_statut_campagne SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_statut_campagne)
);

-- Table des statuts d'écart d'inventaire
CREATE TABLE statut_ecart(
   Id_statut_ecart SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_statut_ecart)
);

-- Table des statuts d'ajustement de stock
CREATE TABLE statut_ajustement(
   Id_statut_ajustement SERIAL,
   libelle VARCHAR(50),
   PRIMARY KEY(Id_statut_ajustement)
);

-- Table campagne d'inventaire
CREATE TABLE campagne_inventaire(
   Id_campagne_inventaire SERIAL,
   date_debut DATE,
   date_fin DATE,
   date_creation DATE,
   description VARCHAR(255),
   Id_statut_campagne INTEGER NOT NULL,
   Id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(Id_campagne_inventaire),
   FOREIGN KEY(Id_statut_campagne) REFERENCES statut_campagne(Id_statut_campagne),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur)
);

-- Table de liaison campagne-depot (une campagne peut cibler plusieurs dépôts)
CREATE TABLE campagne_depot(
   Id_campagne_inventaire INTEGER,
   Id_depot INTEGER,
   PRIMARY KEY(Id_campagne_inventaire, Id_depot),
   FOREIGN KEY(Id_campagne_inventaire) REFERENCES campagne_inventaire(Id_campagne_inventaire),
   FOREIGN KEY(Id_depot) REFERENCES depot(Id_depot)
);

-- Table de liaison campagne-produit (une campagne peut cibler certains produits, si vide = tous)
CREATE TABLE campagne_produit(
   Id_campagne_inventaire INTEGER,
   Id_produit INTEGER,
   PRIMARY KEY(Id_campagne_inventaire, Id_produit),
   FOREIGN KEY(Id_campagne_inventaire) REFERENCES campagne_inventaire(Id_campagne_inventaire),
   FOREIGN KEY(Id_produit) REFERENCES produit(Id_produit)
);

-- Table comptage inventaire (saisie des quantités réelles)
CREATE TABLE comptage_inventaire(
   Id_comptage_inventaire SERIAL,
   quantite_systeme INTEGER,
   quantite_reelle INTEGER,
   date_saisie DATE,
   Id_campagne_inventaire INTEGER NOT NULL,
   Id_stock INTEGER NOT NULL,
   Id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(Id_comptage_inventaire),
   FOREIGN KEY(Id_campagne_inventaire) REFERENCES campagne_inventaire(Id_campagne_inventaire),
   FOREIGN KEY(Id_stock) REFERENCES stock(Id_stock),
   FOREIGN KEY(Id_utilisateur) REFERENCES utilisateur(Id_utilisateur)
);

-- Table écart inventaire (écarts détectés après comptage)
CREATE TABLE ecart_inventaire(
   Id_ecart_inventaire SERIAL,
   ecart INTEGER,
   valeur_ecart NUMERIC(15,2),
   date_detection DATE,
   justification VARCHAR(255),
   Id_statut_ecart INTEGER NOT NULL,
   Id_comptage_inventaire INTEGER NOT NULL,
   PRIMARY KEY(Id_ecart_inventaire),
   FOREIGN KEY(Id_statut_ecart) REFERENCES statut_ecart(Id_statut_ecart),
   FOREIGN KEY(Id_comptage_inventaire) REFERENCES comptage_inventaire(Id_comptage_inventaire)
);

CREATE TABLE ajustement_stock(
   Id_ajustement_stock SERIAL,
   ancienne_quantite INTEGER,
   nouvelle_quantite INTEGER,
   raison VARCHAR(255),
   justification VARCHAR(255),
   date_proposition DATE,
   date_validation DATE,
   commentaire_rejet VARCHAR(255),
   Id_statut_ajustement INTEGER NOT NULL,
   Id_ecart_inventaire INTEGER NOT NULL,
   Id_propose_par INTEGER NOT NULL,
   Id_valide_par INTEGER,
   PRIMARY KEY(Id_ajustement_stock),
   FOREIGN KEY(Id_statut_ajustement) REFERENCES statut_ajustement(Id_statut_ajustement),
   FOREIGN KEY(Id_ecart_inventaire) REFERENCES ecart_inventaire(Id_ecart_inventaire),
   FOREIGN KEY(Id_propose_par) REFERENCES utilisateur(Id_utilisateur),
   FOREIGN KEY(Id_valide_par) REFERENCES utilisateur(Id_utilisateur)
);


-- Créer la table transfert_stock
CREATE TABLE IF NOT EXISTS transfert_stock (
    id_transfert SERIAL PRIMARY KEY,
    reference VARCHAR(50) UNIQUE,
    quantite INTEGER NOT NULL,
    date_transfert TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    motif VARCHAR(255),
    statut VARCHAR(20) DEFAULT 'EN_COURS',  -- EN_COURS, VALIDE, ANNULE
    id_stock INTEGER NOT NULL,
    id_emplacement_source INTEGER NOT NULL,
    id_emplacement_destination INTEGER NOT NULL,
    id_utilisateur INTEGER NOT NULL,
    id_mvt_stock_sortie INTEGER,
    id_mvt_stock_entree INTEGER,
    FOREIGN KEY (id_stock) REFERENCES stock(id_stock),
    FOREIGN KEY (id_emplacement_source) REFERENCES emplacement(id_emplacement),
    FOREIGN KEY (id_emplacement_destination) REFERENCES emplacement(id_emplacement),
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur),
    FOREIGN KEY (id_mvt_stock_sortie) REFERENCES mvt_stock(id_mvt_stock),
    FOREIGN KEY (id_mvt_stock_entree) REFERENCES mvt_stock(id_mvt_stock)
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_transfert_stock_date ON transfert_stock(date_transfert DESC);
CREATE INDEX IF NOT EXISTS idx_transfert_stock_statut ON transfert_stock(statut);
CREATE INDEX IF NOT EXISTS idx_transfert_stock_stock ON transfert_stock(id_stock);

-- Commentaires
COMMENT ON TABLE transfert_stock IS 'Table des transferts de stock entre emplacements';
COMMENT ON COLUMN transfert_stock.reference IS 'Référence unique du transfert (ex: TRF-20260131-001)';
COMMENT ON COLUMN transfert_stock.statut IS 'Statut du transfert: EN_COURS, VALIDE, ANNULE';

