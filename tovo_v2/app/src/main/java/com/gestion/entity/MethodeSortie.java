package com.gestion.entity;

/**
 * Méthode de SORTIE PHYSIQUE des stocks (ordre de sélection des lots)
 * Détermine QUEL LOT sort en premier
 * 
 * NOTE: CMUP n'est PAS une méthode de sortie, c'est une méthode de VALORISATION
 * La valorisation (prix de sortie) est gérée séparément via TypeValeurSortie
 * 
 * - FIFO: Premier Entré, Premier Sorti (par date de création)
 * - FEFO: Premier Expiré, Premier Sorti (par date DLC)
 * - LIFO: Dernier Entré, Premier Sorti (par date de création inverse)
 */
public enum MethodeSortie {
    FIFO("Premier entré, premier sorti"),
    FEFO("Premier expiré, premier sorti"),
    LIFO("Dernier entré, premier sorti");

    private final String description;

    MethodeSortie(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
