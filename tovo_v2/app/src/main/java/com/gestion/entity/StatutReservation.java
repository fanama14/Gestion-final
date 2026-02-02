package com.gestion.entity;

public enum StatutReservation {
    ACTIVE("Reservation active"),
    LIBEREE("Reservation liberee"),
    CONSOMMEE("Reservation consommee"),
    ANNULEE("Reservation annulee");

    private final String description;

    StatutReservation(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
