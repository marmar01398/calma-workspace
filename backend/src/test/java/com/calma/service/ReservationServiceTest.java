package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock ReservationRepository reservations;
    @Mock SalleRepository salles;
    @Mock UtilisateurRepository utilisateurs;
    @Mock DisponibiliteService disponibilites;
    @Mock TarifService tarifs;
    @InjectMocks ReservationService service;

    private final LocalDate demain = LocalDate.now().plusDays(1);
    private final LocalTime dix = LocalTime.of(10, 0);
    private final LocalTime douze = LocalTime.of(12, 0);
    private final Utilisateur client = new Utilisateur();
    private final Salle salle = new Salle();

    private Dto.ReservationForm formulaire(Long salleId) {
        return new Dto.ReservationForm(salleId, demain, dix, douze, TypeReservation.REVISION_PERSONNELLE, null);
    }

    private void clientEtSalleConnus() {
        salle.setId(1L);
        salle.setCapacite(8);
        when(utilisateurs.findByEmail("c@mail.com")).thenReturn(Optional.of(client));
        when(salles.findByIdForUpdate(1L)).thenReturn(Optional.of(salle));
    }

    @Test
    void reserveUneSalleEnSolo() {
        clientEtSalleConnus();
        when(disponibilites.estLibre(1L, demain, dix, douze)).thenReturn(true);
        when(reservations.save(any())).thenAnswer(i -> i.getArgument(0));
        when(tarifs.calculer(salle, dix, douze)).thenReturn(new TarifService.Prix(new BigDecimal("10"), 2, "HEURE"));
        Reservation r = service.reserver("c@mail.com", formulaire(1L));
        assertEquals(StatutReservation.CONFIRMEE, r.getStatut());
        assertEquals(1, r.getNbParticipants());
        assertEquals(0, new BigDecimal("10").compareTo(r.getPrix()));
        assertSame(client, r.getClient());
        verify(disponibilites).verifierCreneau(demain, dix, douze);
    }

    @Test
    void refuseUnCreneauDejaPris() {
        clientEtSalleConnus();
        when(disponibilites.estLibre(1L, demain, dix, douze)).thenReturn(false);
        BusinessException e = assertThrows(BusinessException.class, () -> service.reserver("c@mail.com", formulaire(1L)));
        assertEquals(HttpStatus.CONFLICT, e.getStatut());
        assertTrue(e.getMessage().contains("autre créneau ou une autre salle"));
        verify(reservations, never()).save(any());
    }

    @Test
    void refuseUneSalleInconnue() {
        when(utilisateurs.findByEmail("c@mail.com")).thenReturn(Optional.of(client));
        when(salles.findByIdForUpdate(2L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.reserver("c@mail.com", formulaire(2L)));
    }
}
