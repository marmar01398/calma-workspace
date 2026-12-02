package com.calma.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class ReservationConcurrenceTest {

    @Test
    @Disabled("US4.3 en cours : test d'intégration à écrire avec PostgreSQL, deux demandes lancées en parallèle")
    void uneSeuleReservationEstConfirmeePourDeuxDemandesSimultanees() {
        // TODO : lancer deux threads qui réservent le même créneau et vérifier qu'une seule réussit
    }
}
