package org.example.model;

public enum StatutReservation {
    CONFIRMEE("Confirmée"),
    ANNULEE("Annulée"),
    EN_ATTENTE("En attente");

    private final String libelle;

    StatutReservation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}