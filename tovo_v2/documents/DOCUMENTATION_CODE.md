# 📚 Documentation Technique - Inventis Pro

## 🎨 Système de Gestion Commerciale

> **Version**: 2.0 - Refonte Design  
> **Date**: Février 2026  
> **Stack**: Spring Boot + Thymeleaf + Bootstrap 5

---

## 📋 Table des Matières

1. [Vue d'ensemble](#vue-densemble)
2. [Architecture du Projet](#architecture-du-projet)
3. [Système de Design](#système-de-design)
4. [Structure des Templates](#structure-des-templates)
5. [Modules Fonctionnels](#modules-fonctionnels)
6. [Guide CSS](#guide-css)
7. [Composants UI](#composants-ui)
8. [Navigation](#navigation)
9. [Responsive Design](#responsive-design)
10. [WebSocket & Temps Réel](#websocket--temps-réel)

---

## 🌐 Vue d'ensemble

**Inventis Pro** est une application de gestion commerciale complète comprenant :

- 🛒 **Module Achats** : Demandes d'achat, bons de commande, réceptions
- 💼 **Module Ventes** : Clients, devis, commandes, facturation
- 📦 **Module Stock** : Produits, lots, mouvements, transferts
- 🏢 **Module Entrepôts** : Sites, dépôts, emplacements
- 📊 **Module Inventaires** : Campagnes d'inventaire, comptages
- 📈 **Module KPI** : Tableaux de bord analytiques

---

## 🏗️ Architecture du Projet

```
app/
├── src/main/
│   ├── java/com/gestion/
│   │   ├── config/          # Configuration Spring Security, WebSocket
│   │   ├── controller/      # Contrôleurs MVC
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── entity/          # Entités JPA
│   │   ├── repository/      # Repositories Spring Data
│   │   └── service/         # Services métier
│   └── resources/
│       ├── static/
│       │   └── css/
│       │       └── style.css    # 🎨 Feuille de style principale
│       └── templates/
│           ├── layout/
│           │   └── main.html    # 📐 Layout principal avec Navbar
│           ├── dashboard.html   # 🏠 Page d'accueil
│           ├── auth/            # Pages d'authentification
│           └── [modules]/       # Templates par module
```

---

## 🎨 Système de Design

### Palette de Couleurs

La nouvelle palette utilise des tons **Émeraude** et **Cuivre** pour un look professionnel et moderne :

| Variable | Couleur | Utilisation |
|----------|---------|-------------|
| `--primary-color` | `#059669` | Éléments principaux, CTAs |
| `--primary-dark` | `#047857` | Hover états, accents |
| `--primary-light` | `#d1fae5` | Backgrounds légers |
| `--secondary-color` | `#b45309` | Accents cuivrés |
| `--success-color` | `#22c55e` | Validations, succès |
| `--warning-color` | `#eab308` | Alertes, attentions |
| `--danger-color` | `#dc2626` | Erreurs, suppressions |
| `--info-color` | `#0891b2` | Informations |

### Typographie

```css
font-family: 'Poppins', 'Segoe UI', system-ui, sans-serif;
```

**Poids utilisés** :
- `400` : Texte normal
- `500` : Semi-gras (labels)
- `600` : Gras (titres secondaires)
- `700` : Extra gras (titres principaux)

### Ombres

```css
--shadow-xs: 0 1px 2px rgba(0, 0, 0, 0.05);
--shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.1);
--shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
--shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
--shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
```

### Rayons de bordure

```css
--radius-sm: 0.375rem;    /* Petits éléments */
--radius: 0.5rem;         /* Standard */
--radius-lg: 0.75rem;     /* Cartes, boutons */
--radius-xl: 1rem;        /* Grandes cartes */
--radius-full: 9999px;    /* Badges, avatars */
```

---

## 📐 Structure des Templates

### Layout Principal (`main.html`)

Le layout utilise Thymeleaf Layout Dialect pour la composition :

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org" 
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout">
<head>
    <!-- Meta, CSS, Fonts -->
</head>
<body>
    <div class="wrapper">
        <!-- Navbar fixe en haut -->
        <nav id="main-navbar">
            <!-- Logo, Navigation, User -->
        </nav>
        
        <!-- Menu Mobile (responsive) -->
        <div class="mobile-menu" id="mobileMenu">
            <!-- Liens de navigation mobile -->
        </div>
        
        <!-- Contenu Principal -->
        <div id="content">
            <div class="container-fluid p-4">
                <!-- Messages Flash -->
                <div layout:fragment="content"></div>
            </div>
        </div>
    </div>
    
    <!-- Scripts -->
    <th:block layout:fragment="scripts"></th:block>
</body>
</html>
```

### Pages Enfants

Les pages utilisent le décorateur de layout :

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      layout:decorate="~{layout/main}">
<head>
    <title>Titre de la Page</title>
</head>
<body>
    <div layout:fragment="content">
        <!-- Contenu spécifique de la page -->
    </div>
    
    <th:block layout:fragment="scripts">
        <!-- Scripts spécifiques -->
    </th:block>
</body>
</html>
```

---

## 🧩 Modules Fonctionnels

### 1. Module Achats (Approvisionnement)

**Routes principales** :
- `/demandes-achat` - Liste des demandes
- `/demandes-achat/new` - Nouvelle demande
- `/bons-commande` - Bons de commande
- `/bon-reception` - Réceptions marchandises
- `/factures-fournisseur` - Factures fournisseurs
- `/fournisseurs` - Gestion fournisseurs
- `/articles` - Catalogue articles

**Autorisations** : `ADMIN`, `RESPONSABLE_ACHAT`, `MAGASINIER`

### 2. Module Ventes (Commercial)

**Routes principales** :
- `/clients` - Fichier clients
- `/devis` - Devis et propositions
- `/commandes-client` - Commandes clients
- `/livraison/commandes-a-livrer` - Expéditions
- `/facturation/factures` - Facturation
- `/paiements` - Encaissements

**Autorisations** : `ADMIN`, `RESPONSABLE_VENTES`, `CAISSIER`

### 3. Module Stock (Logistique)

**Routes principales** :
- `/stocks/dashboard` - Tableau de bord stock
- `/valorisation-stock` - Valorisation
- `/produits` - Gestion produits
- `/stocks` - État des stocks
- `/lots` - Traçabilité lots
- `/mouvements` - Mouvements stock
- `/transferts` - Transferts inter-dépôts
- `/reservations` - Réservations

**Autorisations** : `ADMIN`, `RESPONSABLE_STOCK`, `MAGASINIER`

### 4. Module Entrepôts (Infrastructure)

**Routes principales** :
- `/sites` - Sites géographiques
- `/depots` - Entrepôts
- `/emplacements` - Emplacements
- `/unites` - Unités de mesure

**Autorisations** : `ADMIN`, `RESPONSABLE_STOCK`, `MAGASINIER`

### 5. Module Inventaires (Contrôle)

**Routes principales** :
- `/inventaires/campagnes` - Campagnes d'inventaire

**Autorisations** : `ADMIN`, `RESPONSABLE_INVENTAIRE`, `MAGASINIER`

### 6. Administration

**Routes principales** :
- `/utilisateurs` - Gestion utilisateurs
- `/export` - Export données audit

**Autorisations** : `ADMIN` uniquement

---

## 🎯 Guide CSS

### Variables CSS Principales

```css
:root {
    /* Couleurs */
    --primary-color: #059669;
    --primary-dark: #047857;
    --primary-light: #d1fae5;
    
    /* Transitions */
    --transition-fast: 150ms ease;
    --transition-normal: 250ms ease;
    
    /* Layout */
    --navbar-height: 70px;
}
```

### Classes Utilitaires

#### Backgrounds
```html
<div class="bg-primary-light">...</div>
<div class="bg-success-light">...</div>
<div class="bg-warning-light">...</div>
<div class="bg-danger-light">...</div>
```

#### Textes
```html
<span class="text-primary">Texte émeraude</span>
<span class="text-success">Texte succès</span>
<span class="text-danger">Texte erreur</span>
```

#### Typographie
```html
<span class="fw-medium">Poids 500</span>
<span class="fw-semibold">Poids 600</span>
<span class="fw-bold">Poids 700</span>
```

---

## 🧱 Composants UI

### Cartes Statistiques

```html
<div class="card stat-card stat-primary">
    <div class="card-body">
        <div class="icon bg-primary-light text-primary">
            <i class="bi bi-box-seam"></i>
        </div>
        <div>
            <h3>150</h3>
            <small>Références produits</small>
        </div>
    </div>
</div>
```

**Variantes** : `stat-primary`, `stat-success`, `stat-warning`, `stat-danger`, `stat-info`

### Boutons

```html
<!-- Boutons pleins -->
<button class="btn btn-primary">Principal</button>
<button class="btn btn-success">Succès</button>
<button class="btn btn-warning">Attention</button>
<button class="btn btn-danger">Danger</button>
<button class="btn btn-info">Info</button>
<button class="btn btn-secondary">Secondaire</button>

<!-- Boutons outline -->
<button class="btn btn-outline-primary">Outline</button>

<!-- Tailles -->
<button class="btn btn-primary btn-sm">Petit</button>
<button class="btn btn-primary btn-lg">Grand</button>
```

### Badges

```html
<span class="badge bg-primary">Principal</span>
<span class="badge bg-success">Succès</span>
<span class="badge bg-warning">Attention</span>
<span class="badge bg-danger">Danger</span>

<!-- Badges de statut -->
<span class="badge badge-status-0">Brouillon</span>
<span class="badge badge-status-1">En attente</span>
<span class="badge badge-status-2">Approuvé</span>
<span class="badge badge-status-3">Rejeté</span>
```

### Alertes

```html
<div class="alert alert-success">
    <i class="bi bi-check-circle-fill"></i>
    <span>Opération réussie !</span>
</div>

<div class="alert alert-warning">
    <i class="bi bi-exclamation-triangle-fill"></i>
    <span>Action requise</span>
</div>

<div class="alert alert-danger">
    <i class="bi bi-x-circle-fill"></i>
    <span>Erreur détectée</span>
</div>
```

### Tableaux

```html
<div class="table-container">
    <h5>
        <i class="bi bi-table"></i>
        Titre du tableau
    </h5>
    <table class="table table-hover">
        <thead>
            <tr>
                <th>Colonne 1</th>
                <th>Colonne 2</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>Donnée 1</td>
                <td>Donnée 2</td>
            </tr>
        </tbody>
    </table>
</div>
```

### Formulaires

```html
<div class="form-container">
    <div class="mb-3">
        <label class="form-label">Libellé</label>
        <input type="text" class="form-control" placeholder="Saisissez...">
    </div>
    
    <div class="mb-3">
        <label class="form-label">Sélection</label>
        <select class="form-select">
            <option>Option 1</option>
            <option>Option 2</option>
        </select>
    </div>
    
    <button type="submit" class="btn btn-primary">
        <i class="bi bi-check2"></i>
        Enregistrer
    </button>
</div>
```

---

## 🧭 Navigation

### Navbar Principale

La navigation utilise un système de **dropdowns** avec hover :

```html
<nav id="main-navbar">
    <!-- Logo -->
    <div class="navbar-brand-section">
        <div class="navbar-logo"><i class="bi bi-gem"></i></div>
        <div>
            <h1 class="navbar-title">Inventis Pro</h1>
            <p class="navbar-subtitle">Gestion Commerciale</p>
        </div>
    </div>
    
    <!-- Menu -->
    <div class="navbar-nav-main">
        <!-- Lien simple -->
        <a href="/dashboard" class="nav-dropdown-toggle">
            <i class="bi bi-grid-1x2-fill"></i>
            <span>Accueil</span>
        </a>
        
        <!-- Dropdown -->
        <div class="nav-dropdown">
            <button class="nav-dropdown-toggle">
                <i class="bi bi-cart-fill"></i>
                <span>Achats</span>
                <i class="bi bi-chevron-down"></i>
            </button>
            <div class="nav-dropdown-menu">
                <span class="nav-section-label">Section</span>
                <a href="/route" class="nav-dropdown-item">
                    <i class="bi bi-icon"></i>
                    <span>Lien</span>
                </a>
            </div>
        </div>
    </div>
    
    <!-- Utilisateur -->
    <div class="navbar-user-section">
        <div class="user-info">
            <div class="user-avatar">U</div>
            <span class="user-name">Utilisateur</span>
        </div>
        <button class="btn-logout">
            <i class="bi bi-power"></i>
            <span>Quitter</span>
        </button>
    </div>
</nav>
```

### Sécurité avec Spring Security

Les menus sont conditionnés par les rôles :

```html
<!-- Visible pour ADMIN et RESPONSABLE_ACHAT -->
<div sec:authorize="hasAnyAuthority('ADMIN', 'RESPONSABLE_ACHAT')">
    <a href="/demandes-achat">Demandes</a>
</div>

<!-- Visible uniquement pour ADMIN -->
<div sec:authorize="hasAuthority('ADMIN')">
    <a href="/utilisateurs">Utilisateurs</a>
</div>
```

---

## 📱 Responsive Design

### Breakpoints

| Breakpoint | Largeur | Comportement |
|------------|---------|--------------|
| Desktop | > 1200px | Navbar complète |
| Laptop | 992px - 1200px | Menu compact |
| Tablet | 768px - 992px | Menu hamburger |
| Mobile | < 768px | Menu mobile plein écran |

### Menu Mobile

Sur mobile, le menu devient un panneau plein écran :

```html
<!-- Bouton hamburger -->
<button class="navbar-mobile-toggle" id="mobileMenuToggle">
    <i class="bi bi-list"></i>
</button>

<!-- Menu mobile -->
<div class="mobile-menu" id="mobileMenu">
    <div class="mobile-nav-section">
        <div class="mobile-nav-title">Section</div>
        <a href="/route" class="mobile-nav-link">
            <i class="bi bi-icon"></i>
            <span>Lien</span>
        </a>
    </div>
</div>
```

### JavaScript Toggle

```javascript
document.getElementById('mobileMenuToggle').addEventListener('click', function() {
    document.getElementById('mobileMenu').classList.toggle('active');
    this.querySelector('i').classList.toggle('bi-list');
    this.querySelector('i').classList.toggle('bi-x-lg');
});
```

---

## ⚡ WebSocket & Temps Réel

### Configuration

L'application utilise SockJS + STOMP pour les notifications temps réel :

```javascript
const socket = new SockJS('/ws-stock');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    // Abonnements aux topics
    stompClient.subscribe('/topic/stock', handleStockNotification);
    stompClient.subscribe('/topic/alertes', handleAlertNotification);
    stompClient.subscribe('/topic/mouvements', handleMouvementNotification);
});
```

### Indicateur de Connexion

```html
<div id="wsStatus" class="badge position-fixed bottom-0 end-0 m-3">
    <span id="wsStatusIcon">●</span>
    <span id="wsStatusText">Hors ligne</span>
</div>
```

### Types de Notifications

| Type | Icône | Couleur |
|------|-------|---------|
| INFO | `bi-info-circle-fill` | Bleu |
| ALERTE | `bi-exclamation-triangle-fill` | Orange |
| CRITIQUE | `bi-exclamation-octagon-fill` | Rouge |
| ENTREE | `bi-box-arrow-in-down-right` | Vert |
| SORTIE | `bi-box-arrow-up-right` | Bleu principal |

---

## 📦 Dépendances Frontend

```html
<!-- Google Fonts -->
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap">

<!-- Bootstrap 5.3.2 -->
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>

<!-- Bootstrap Icons 1.11.1 -->
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">

<!-- Font Awesome 6.4.2 -->
<link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">

<!-- WebSocket -->
<script src="https://cdnjs.cloudflare.com/ajax/libs/sockjs-client/1.6.1/sockjs.min.js"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/stomp.js/2.3.3/stomp.min.js"></script>
```

---

## 🔒 Rôles et Permissions

| Rôle | Valeur | Accès |
|------|--------|-------|
| ADMIN | 100 | Accès total |
| RESPONSABLE_ACHAT | 80 | Module Achats complet |
| RESPONSABLE_STOCK | 80 | Module Stock complet |
| RESPONSABLE_INVENTAIRE | 75 | Module Inventaires |
| RESPONSABLE_VENTES | 80 | Module Ventes complet |
| RESPONSABLE_KPI | 70 | Tableaux de bord KPI |
| MAGASINIER | 40 | Opérations stock limitées |
| CAISSIER | 40 | Opérations ventes limitées |
| UTILISATEUR | 20 | Lecture seule |

---

## 📞 Support

Pour toute question technique, consultez :
- La documentation Spring Boot
- Les guides Thymeleaf
- La documentation Bootstrap 5

---

*Documentation générée pour Inventis Pro v2.0 - Février 2026*
