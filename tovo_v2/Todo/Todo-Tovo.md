# 🟦 MODULE ACHAT

## 1️⃣ Demande d’achat

-  Formulaire de demande d’achat
    
-  Sélection article / quantité / urgence
    
-  Justification obligatoire
    
-  Historique des validations
    
-  Notifications aux responsables
    

## 2️⃣ Approbation de la demande

-  Liste des demandes à approuver
    
-  Validation / Refus avec commentaire
    
-  Vérification des droits (RBAC)
    
-  Enregistrement de l’approbateur
    
-  Blocage de modification après validation
    

## 3️⃣ Bon de commande (BC)

-  Génération BC depuis demande approuvée
    
-  Sélection fournisseur
    
-  Calcul automatique :
    
    - Total montant

-  Export PDF
    

## 4️⃣ Validation du BC (Séparation des tâches)

-  Vérifier que le créateur ≠ validateur
    
-  Bloquer auto-validation
    
-  Journaliser validation
    

## 5️⃣ Réception des marchandises

-  Création bon de réception
    
-  Saisie quantités reçues
    
-  Comparaison BC vs Réception
    
-  Gestion des écarts
    
-  Création automatique :
    
    - Mouvement stock ENTRÉE
        
    - Lot
        
    - Emplacement
        

## 6️⃣ Facture fournisseur (3-Way Match)

-  Saisie facture fournisseur
    
-  Vérification automatique :
    
    - BC = Réception = Facture
        
-  Blocage paiement si incohérence
    
-  Statuts facture :
    
    - En attente
        
    - Conforme
        
    - Litige
        

## 7️⃣ Paiement fournisseur

-  Paiement uniquement si facture conforme
    
-  Validation finance
    
-  Historique paiement
    
-  Journalisation complète
    

---

# 🟩 MODULE STOCK

## 8️⃣ Gestion du stock

-  Vue stock temps réel
    
-  Filtres multicritères :
    
    - Produit
        
    - Dépôt
        
    - Emplacement
        
    - Lot
        
    - Statut
        
-  Distinction :
    
    - Stock disponible
        
    - Stock réservé
        

## 9️⃣ Mouvements de stock

-  Types :
    
    - Entrée
        
    - Sortie
        
    - Transfert
        
    - Ajustement
        
-  Enregistrement obligatoire :
    
    - Utilisateur
        
    - Date
        
-  Génération automatique selon action
    

## 🔟 Traçabilité

-  Historique par article
    
-  Historique par lot
    
-  Recherche avancée
    
-  Export audit
    

## 1️⃣1️⃣ Réservation de stock

-  Réserver stock pour :
    
    - Commande client
        
    - Vente
        
-  Bloquer stock réservé
    
-  Libération automatique si annulation
    

## 1️⃣2️⃣ Emplacements

-  Gestion dépôts
    
-  Gestion emplacements internes
    
-  Affectation stock → emplacement
    
-  Transfert entre emplacements
    

## 1️⃣3️⃣ Gestion des lots

-  Création lot automatique à la réception
    
-  Attributs :
    
    - Numéro lot
        
    - Date réception
        
    - DLC / DLUO
        
-  Blocage automatique des lots expirés
    

## 1️⃣4️⃣ FIFO / FEFO

-  Paramétrage par article
    
-  Sortie automatique selon règle
    
-  Priorité FEFO si DLC présente
    
-  Logs de calcul
    



---

# 🟨 MODULE INVENTAIRES

## 1️⃣6️⃣ Inventaire physique

-  Création campagne inventaire
    
-  Blocage des mouvements pendant comptage
    
-  Saisie stock réel
    
-  Comparaison système vs réel
    

## 1️⃣7️⃣ Écarts d’inventaire

-  Calcul automatique des écarts
    
-  Rapport d’écart
    
-  Justification obligatoire
    

## 1️⃣8️⃣ Ajustement de stock

-  Proposition ajustement
    
-  Validation obligatoire
    
-  Génération mouvement ajustement
    
-  Journalisation
    

---

# 🟧 MODULE VENTES

## 1️⃣9️⃣ Devis

-  Création devis
    
-  Calcul prix / remises
    
-  Statuts :
    
    - Brouillon
        
    - Envoyé
        
    - Accepté
        
    - Refusé
        
-  PDF devis
    

## 2️⃣0️⃣ Commande client

-  Création depuis devis accepté
    
-  Réservation automatique du stock
    
-  Vérification disponibilité
    

## 2️⃣1️⃣ Livraison

-  Préparation livraison
    
-  Sortie stock (FIFO / FEFO)
    
-  Bon de livraison
    
-  Signature réception
    

## 2️⃣2️⃣ Facturation client

-  Génération facture
    
-  Numérotation légale
    
-  Comptabilisation
    

## 2️⃣3️⃣ Encaissement

-  Paiement :
    
    - Espèces
        
    - Virement
        
    - Mobile money
        
-  Suivi impayés
    
-  Lettrage facture / paiement
    
---

# 📊 KPI / TABLEAUX DE BORD

## 2️⃣9️⃣ KPI Achat

-  Délai moyen achat
    
-  Taux refus
    
-  Fournisseurs performants
    

## 3️⃣0️⃣ KPI Stock

-  Taux rotation
    
-  Stock dormant
    
-  Valeur stock
    

## 3️⃣1️⃣ KPI Vente

-  Chiffre d’affaires
    
-  Panier moyen
    
-  Clients actifs
    

## 3️⃣2️⃣ Dashboards dynamiques

-  Dashboard par rôle
    
-  Graphiques temps réel
    
-  Export Excel / PDF
    

Parfait.  
Voici une **répartition équitable, claire et réaliste** de ton **ERP Achats – Stock – Ventes – Inventaires – KPI** pour ton groupe :

> 🎯 Objectif :  
> Chaque membre a **un périmètre fonctionnel complet** + **des responsabilités techniques cohérentes**, sans surcharge.

---

# 🧑‍🤝‍🧑 Répartition globale

|Membre|Périmètre principal|
|---|---|
|**Sena**|**ACHATS**|
|**Jordi**|**STOCK**|
|**Laurent**|**INVENTAIRES + LOGIQUE MOUVEMENTS**|
|**Itokiana**|**VENTES**|
|**Nathan**|**KPI + DASHBOARDS + REPORTING**|

Chaque module a un poids similaire → charge équilibrée.

---

# 🟦 Sena – Module ACHAT

Responsable du cycle fournisseur **de A à Z**

### Sena prend en charge :

### 1️⃣ Demande d’achat

- Formulaire
    
- Sélection article / quantité
    
- Justification
    
- Historique
    
- Notifications
    

### 2️⃣ Approbation

- Liste des demandes
    
- Validation / Refus
    
- RBAC
    
- Enregistrement approbateur
    
- Blocage après validation
    

### 3️⃣ Bon de commande

- Génération BC
    
- Sélection fournisseur
    
- Calcul montants
    
- Export PDF
    

### 4️⃣ Validation BC

- Vérification créateur ≠ validateur
    
- Blocage auto-validation
    
- Journalisation
    

### 6️⃣ Facture fournisseur

- Saisie facture
    
- 3-Way Match (BC – Réception – Facture)
    
- Gestion statuts
    

### 7️⃣ Paiement fournisseur

- Paiement si conforme
    
- Validation finance
    
- Historique
    
- Logs
    


# 🟩 Jordi – Module STOCK

Responsable du **stock réel**

### Jordi gère :

### 8️⃣ Gestion stock

- Vue temps réel
    
- Filtres
    
- Disponible vs réservé
    

### 9️⃣ Mouvements

- Entrée
    
- Sortie
    
- Transfert
    
- Ajustement
    
- Enregistrement utilisateur/date
    

### 1️⃣1️⃣ Réservations

- Réserver stock
    
- Blocage
    
- Libération
    

### 1️⃣2️⃣ Emplacements

- Dépôts
    
- Emplacements
    
- Affectation
    
- Transferts
    

### 1️⃣3️⃣ Lots

- Création auto
    
- DLC / DLUO
    
- Blocage lots expirés
    

### 1️⃣4️⃣ FIFO / FEFO

- Paramétrage
    
- Sorties automatiques
    
- Logs
    

# 🟨 Laurent – Inventaires + Écarts + Ajustements

Responsable du **contrôle et fiabilité**

### Laurent gère :

### 1️⃣6️⃣ Inventaire

- Campagne
    
- Blocage des mouvements
    
- Saisie réel
    
- Comparaison
    

### 1️⃣7️⃣ Écarts

- Calcul
    
- Rapport
    
- Justifications
    

### 1️⃣8️⃣ Ajustements

- Propositions
    
- Validation
    
- Génération mouvement
    
- Logs
    

### 🔟 Traçabilité

- Historique article
    
- Historique lot
    
- Recherche
    
- Export audit
    

# 🟧 Itokiana – Module VENTES

Responsable du **cycle client**

### Itokiana gère :

### 1️⃣9️⃣ Devis

- Création
    
- Calcul prix/remise
    
- Statuts
    
- PDF
    

### 2️⃣0️⃣ Commande client

- Création
    
- Réservation stock
    
- Vérification dispo
    

### 2️⃣1️⃣ Livraison

- Préparation
    
- Sortie stock
    
- Bon livraison
    
- Signature
    

### 2️⃣2️⃣ Facturation

- Génération
    
- Numérotation
    
- Comptabilisation
    

### 2️⃣3️⃣ Encaissement

- Espèces
    
- Virement
    
- Mobile money
    
- Impayés
    
- Lettrage
    

# 📊 Nathan – KPI & Dashboards

Responsable du **pilotage**

### Nathan gère :

### 2️⃣9️⃣ KPI Achats

- Délais
    
- Taux refus
    
- Performance fournisseurs
    

### 3️⃣0️⃣ KPI Stock

- Rotation
    
- Dormant
    
- Valeur
    

### 3️⃣1️⃣ KPI Ventes

- CA
    
- Panier
    
- Clients
    

### 3️⃣2️⃣ Dashboards

- Par rôle
    
- Graphiques temps réel
    
- Export Excel / PDF
    

