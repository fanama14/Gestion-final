# Gestion Stock - Application Spring Boot

Application de gestion de stock avec backoffice pour la gestion des achats et ventes.

## Prérequis

- Java 17 ou supérieur
- Maven 3.6+
- PostgreSQL 12+

## Configuration de la base de données

1. Créez une base de données PostgreSQL :

```sql
CREATE DATABASE gestion_stock;
```

2. Modifiez les paramètres de connexion dans `src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gestion_stock
spring.datasource.username=votre_utilisateur
spring.datasource.password=votre_mot_de_passe
```

## Lancement de l'application

```bash
cd app
mvn spring-boot:run
```

L'application sera accessible sur : http://localhost:8080

## Initialisation des données

Pour initialiser les données de base (rôles, types de mouvement, unités, etc.), modifiez `application.properties` :

```properties
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

Puis redémarrez l'application une fois. Ensuite, remettez `spring.sql.init.mode=never`.

## Création du premier utilisateur

Accédez à http://localhost:8080/register pour créer votre premier compte utilisateur.

## Fonctionnalités

### Gestion des Achats
- Demandes d'achat avec workflow de validation
- Bons de commande fournisseur
- Réception des marchandises

### Gestion des Ventes
- Gestion des clients
- Factures proforma
- Bons de commande client

### Gestion du Stock
- Produits et articles
- Gestion des lots (DLC/DLUO)
- Mouvements de stock
- Emplacements et dépôts

### Administration
- Gestion des utilisateurs
- Rôles et droits

## Structure du projet

```
app/
├── src/main/java/com/gestion/
│   ├── GestionStockApplication.java
│   ├── config/
│   │   └── SecurityConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── DashboardController.java
│   │   ├── ProduitController.java
│   │   └── ...
│   ├── entity/
│   │   ├── Utilisateur.java
│   │   ├── Produit.java
│   │   └── ...
│   ├── repository/
│   │   ├── UtilisateurRepository.java
│   │   └── ...
│   └── service/
│       ├── UtilisateurService.java
│       └── ...
└── src/main/resources/
    ├── application.properties
    ├── data.sql
    ├── static/css/style.css
    └── templates/
        ├── layout/main.html
        ├── dashboard.html
        └── ...
```

## Technologies utilisées

- Spring Boot 3.2
- Spring Security
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Bootstrap 5
- Lombok
