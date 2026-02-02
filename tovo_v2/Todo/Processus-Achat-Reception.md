# Processus Achat → Réception (ADMIN)

## 📋 ÉTAPE 1 : Demande d'Achat

**URL :** `/demandes-achat/new`

1. Créer une nouvelle demande d'achat
2. Remplir la description
3. Sauvegarder (Statut : **Brouillon**)
4. Cliquer sur **Soumettre** (Statut : **Soumis**)

**URL :** `/demandes-achat/view/{id}`

5. Cliquer sur **Valider** (Statut : **Validé**)

---

## 📄 ÉTAPE 2 : Bon de Commande

**URL :** `/bons-commande/new`

1. Sélectionner la demande d'achat validée
2. Choisir un fournisseur
3. Ajouter les articles et quantités
4. Sauvegarder (Statut : **Brouillon**)

**URL :** `/bons-commande/view/{id}`

5. Cliquer sur **Envoyer** (Statut : **Envoyé**)
6. Cliquer sur **Confirmer** (Statut : **Confirmé**)

---

## 📦 ÉTAPE 3 : Bon de Réception

**URL :** `/bons-commande/view/{id}` (Bon confirmé)

1. Cliquer sur **Créer réception** (Statut : **En attente**)

**URL :** `/bon-reception` (Liste)

2. Cliquer sur l'icône engrenage **Préparer**

**URL :** `/bon-reception/preparer/{id}`

3. Remplir pour chaque article :
   - Date fabrication
   - Date DLC
   - Date DLUO
   - Dépôt
   - Emplacement
4. Cliquer sur **Enregistrer la préparation** (Statut : **Préparé**)

**URL :** `/bon-reception` (Liste)

5. Cliquer sur l'icône check **Valider** (Statut : **Validé**)

---

## ✅ Résultat Final

- Bon de réception validé
- Stock mis à jour automatiquement
- Lots créés pour chaque article reçu
