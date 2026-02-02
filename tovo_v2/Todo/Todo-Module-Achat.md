# 🟦 MODULE ACHAT - Todo List

## 1️⃣ Demande d'achat
- [x] Formulaire de demande d'achat
- [x] Sélection article / quantité / urgence
- [x] Justification obligatoire
- [x] Historique des validations
- [x] Notifications aux responsables

## 2️⃣ Approbation de la demande
- [x] Liste des demandes à approuver
- [x] Validation / Refus avec commentaire
- [x] Vérification des droits (RBAC)
- [x] Enregistrement de l'approbateur
- [x] Blocage de modification après validation

## 3️⃣ Bon de commande (BC)
- [x] Génération BC depuis demande approuvée
- [x] Sélection fournisseur
- [x] Calcul automatique :
  - [x] Total montant
- [x] Export PDF

## 4️⃣ Validation du BC (Séparation des tâches)
- [x] Vérifier que le créateur ≠ validateur
- [x] Bloquer auto-validation
- [x] Journaliser validation

## 5️⃣ Réception des marchandises
- [x] Création bon de réception
- [x] Saisie quantités reçues
- [x] Comparaison BC vs Réception
- [x] Gestion des écarts
- [x] Création automatique :
  - [x] Mouvement stock ENTRÉE
  - [x] Lot
  - [x] Emplacement

## 6️⃣ Facture fournisseur (3-Way Match)
- [ ] Saisie facture fournisseur
- [ ] Vérification automatique :
  - [ ] BC = Réception = Facture
- [ ] Blocage paiement si incohérence
- [ ] Statuts facture :
  - [ ] En attente
  - [ ] Conforme
  - [ ] Litige

## 7️⃣ Paiement fournisseur
- [ ] Paiement uniquement si facture conforme
- [ ] Validation finance
- [ ] Historique paiement
- [ ] Journalisation complète

# remarque 

- Status bon de reception != valide (tsy mahazo manao facture)

- Magasinier 
  afaka manao demande d'achat 
  izy koa afaka manao reception
 verifieo ny zavatra afaka ataony (chatgpt na copilote) de amboary 

- demandes-achat 
tokony afaka ordonnena colonne numerique

- Bon de commande 
asio filtre multicritere comme demandes-achat 
izay colonne numerique tokony afaka ordonnena koa

-recepetion 
asio filtre multicritere comme demandes-achat 
izay colonne numerique tokony afaka ordonnena koa

- Facture fournisseur 
asio filtre multicritere comme demandes-achat 
izay colonne numerique tokony afaka ordonnena koa

- Fournisseur 
asio filtre multicritere comme demandes-achat 
izay colonne numerique tokony afaka ordonnena koa

- Article 
asio filtre multicritere comme demandes-achat 
izay colonne numerique tokony afaka ordonnena koa
asio colonne prix : ilay prix ataovy fournissuer par defaut de afaka miova ilay user aveo (anaty filtre io choix fournisseur io) 

- PDF rehetra ataovy milay

