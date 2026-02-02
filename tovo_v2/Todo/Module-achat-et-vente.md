## ACHAT
- Demande d'achat:
	Un employé demande l’autorisation d’acheter quelque chose

- Approbation:
	Un responsable valide ou refuse la demande

- Bon de commande:
	Document officiel envoyé au fournisseur
	Engagement de l’entreprise

- Validation bon de commande:
	Celui qui crée le BC **ne peut pas l’approuver**

- Réception:
	Les marchandises arrivent
	- **vérifie la quantité**
	- **enregistre l’entrée en stock**

- Facture fournisseur:
	Le fournisseur envoie sa facture
	La finance vérifie que :
	- BC = Réception = Facture (3 Way Match)

- Paiement:
	La facture est payée seulement si tout est conforme

## STOCK
- Stock:
	Quantité réelle d’articles disponibles(avec filtre multicritère)

- Mouvement de stock:
	Type de mouvement:
	- Entrer
	- Sortie

- Traçabilité:
	Chaque mouvement doit enregistrer :
	- qui a fait l’action
	- quand
	- pourquoi

- Reservation:
	Des stock peuvent etre reserver pour une vente ou commande de client.

- Emplacement:
	C’est **l’endroit précis** où se trouve un article **à l’intérieur d’un dépôt**.

- Transfert de stock:
	Changement de l'emplacement du stock.

- Lot:
	Groupe d’articles fabriqués ou reçus ensemble

- Verification necessaire:
	- **DLC** : Date limite de consommation (interdit après)
	- **DLUO** : Date limite d’utilisation optimale (qualité baisse)
	Le système doit **bloquer automatiquement** les lots expirés

- FIFO:
	Le premier entré est le premier sorti

- FEFO:
	Celui qui expire le plus tôt sort en premier

- Valorisation du stock:
	Donner une **valeur en argent** au stock

## INVENTAIRES
- Inventaire:
	Comparer stock theorique et reel

- Écart d’inventaire:
	Différence entre réel et système

- Ajustement de stock:
	Correction du stock dans le systeme (quantiter) toujours avec validation

## VENTES
- Devis:
	Proposition de prix au client

- Commande client:
	Le client accepte le devis

- Réservation de stock:
	Le stock est bloqué pour ce client

- Livraison:
	Sortie physique du stock

- Facture:
	Document comptable officiel

- Encaissement:
	Paiement du client

## GESTION DES UTILISATEURS ET SÉCURITÉ
- RBAC:
	Droits selon le rôle

- ABAC:
	Un magasinier peut voir **seulement son dépôt**

- Séparation des tâches:
	Une même personne **ne doit jamais tout faire**

- Journalisation:
	Historique **non modifiable**

## KPI (INDICATEURS) /Tableaux de bord
Chiffres pour mesurer la performance
Change selon le role de l'utilisateur connecter.