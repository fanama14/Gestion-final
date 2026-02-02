package com.gestion.entity;

/**
 * Type de valorisation pour les sorties de stock
 * - COUT_REEL: Valorisation au prix unitaire du lot (prix d'achat réel)
 * - CMUP: Valorisation au Coût Moyen Unitaire Pondéré
 */
public enum TypeValeurSortie {
    COUT_REEL("Coût réel (prix du lot)"),
    CMUP("Coût Moyen Unitaire Pondéré");

    private final String description;

    TypeValeurSortie(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
