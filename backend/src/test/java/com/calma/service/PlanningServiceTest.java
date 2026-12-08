package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.modele.*;
import com.calma.repository.PaiementRepository;
import com.calma.repository.ReservationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlanningServiceTest {
    @Mock ReservationRepository reservations;
    @Mock PaiementRepository paiements;
    @InjectMocks PlanningService service;

    private final LocalDate jour = LocalDate.of(2026, 12, 10);

    private Reservation reservation(long id, int heure) {
        Utilisateur client = new Utilisateur();
        client.setNom("Client " + id);
        Salle salle = new Salle();
        salle.setNom("Salle " + id);
        Reservation r = new Reservation();
        r.setId(id);
        r.setClient(client);
        r.setSalle(salle);
        r.setJour(jour);
        r.setDebut(LocalTime.of(heure, 0));
        r.setFin(LocalTime.of(heure + 1, 0));
        r.setType(TypeReservation.REVISION_PERSONNELLE);
        r.setNbParticipants(1);
        r.setPrix(new BigDecimal("5"));
        return r;
    }

    @Test
    void renvoieUneListeVideSansInterrogerLesPaiements() {
        when(reservations.findByJourAndStatutOrderByDebutAsc(jour, StatutReservation.CONFIRMEE)).thenReturn(List.of());
        assertTrue(service.duJour(jour).isEmpty());
        verifyNoInteractions(paiements);
    }

    @Test
    void indiqueLEtatDuPaiementEtGardeLOrdreDesHeures() {
        when(reservations.findByJourAndStatutOrderByDebutAsc(jour, StatutReservation.CONFIRMEE))
                .thenReturn(List.of(reservation(1, 9), reservation(2, 11)));
        when(paiements.reservationsPayees(List.of(1L, 2L))).thenReturn(List.of(2L));
        List<Dto.ReservationAgentVue> planning = service.duJour(jour);
        assertEquals(2, planning.size());
        assertEquals(LocalTime.of(9, 0), planning.get(0).debut());
        assertFalse(planning.get(0).paye());
        assertTrue(planning.get(1).paye());
        assertEquals("Client 2", planning.get(1).client());
    }
}
