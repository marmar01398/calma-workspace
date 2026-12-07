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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationGroupeTest {
    @Mock ReservationRepository reservations;
    @Mock SalleRepository salles;
    @Mock UtilisateurRepository utilisateurs;
    @Mock DisponibiliteService disponibilites;
    @Mock TarifService tarifs;
    @InjectMocks ReservationService service;

    private final LocalDate demain = LocalDate.now().plusDays(1);
    private final LocalTime dix = LocalTime.of(10, 0);
    private final LocalTime douze = LocalTime.of(12, 0);

    private Dto.ReservationForm reunion(Integer participants) {
        return new Dto.ReservationForm(1L, demain, dix, douze, TypeReservation.REUNION, participants);
    }

    private void clientEtSalleDeHuitPlaces() {
        Salle salle = new Salle();
        salle.setId(1L);
        salle.setCapacite(8);
        when(utilisateurs.findByEmail("c@mail.com")).thenReturn(Optional.of(new Utilisateur()));
        when(salles.findByIdForUpdate(1L)).thenReturn(Optional.of(salle));
    }

    @Test
    void accepteUneReunionDansLaCapaciteEtGardeLeNombreDeParticipants() {
        clientEtSalleDeHuitPlaces();
        when(disponibilites.estLibre(1L, demain, dix, douze)).thenReturn(true);
        when(reservations.save(any())).thenAnswer(i -> i.getArgument(0));
        when(tarifs.calculer(any(), any(), any())).thenReturn(new TarifService.Prix(new BigDecimal("24"), 2, "HEURE"));
        Reservation r = service.reserver("c@mail.com", reunion(6));
        assertEquals(6, r.getNbParticipants());
        assertEquals(TypeReservation.REUNION, r.getType());
    }

    @Test
    void refuseUneSalleTropPetite() {
        clientEtSalleDeHuitPlaces();
        assertThrows(BusinessException.class, () -> service.reserver("c@mail.com", reunion(10)));
        verify(reservations, never()).save(any());
    }

    @Test
    void refuseUneReunionSansNombreDeParticipants() {
        clientEtSalleDeHuitPlaces();
        assertThrows(BusinessException.class, () -> service.reserver("c@mail.com", reunion(null)));
    }
}
