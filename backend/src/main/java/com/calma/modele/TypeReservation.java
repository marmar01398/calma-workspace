package com.calma.modele;

public enum TypeReservation {
    REVISION_PERSONNELLE(false), TACHE_PERSONNELLE(false), REUNION(true), FORMATION_GROUPE(true);

    private final boolean groupe;

    TypeReservation(boolean groupe) {
        this.groupe = groupe;
    }

    /** Vrai si la réservation concerne plusieurs personnes. */
    public boolean groupe() {
        return groupe;
    }
}
