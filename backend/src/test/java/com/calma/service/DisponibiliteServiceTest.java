package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.exception.BusinessException;
import com.calma.modele.Salle;
import com.calma.repository.ReservationRepository;
import com.calma.repository.SalleRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DisponibiliteServiceTest {
    @Mock SalleRepository salles;
    @Mock ReservationRepository reservations;
    @Mock ReglesService regles;
    @InjectMocks DisponibiliteService service;

    private final LocalDate demain = LocalDate.now().plusDays(1);
    private final LocalTime dix = LocalTime.of(10, 0);
    private final LocalTime douze = LocalTime.of(12, 0);

    private Salle salle(long id) {
        Salle s = new Salle();
        s.setId(id);
        return s;
    }

    @Test
    void refuseUneDatePassee() {
        assertThrows(BusinessException.class, () -> service.rechercher(LocalDate.now().minusDays(1), dix, douze, 2));
    }

    @Test
    void refuseUnHoraireHorsDesHeuresDOuverture() {
        assertThrows(BusinessException.class,
                () -> service.rechercher(demain, LocalTime.of(7, 0), LocalTime.of(9, 0), 2));
    }

    @Test
    void refuseUneFinAvantLeDebut() {
        assertThrows(BusinessException.class, () -> service.rechercher(demain, douze, dix, 2));
    }

    @Test
    void neProposeQueLesSallesLibresEtAssezGrandes() {
        when(regles.dureeMaxMinutes()).thenReturn(240);
        when(salles.findByCapaciteGreaterThanEqual(4)).thenReturn(List.of(salle(1), salle(2)));
        when(reservations.sallesOccupees(demain, dix, douze)).thenReturn(List.of(1L));
        List<Salle> resultat = service.rechercher(demain, dix, douze, 4);
        assertEquals(1, resultat.size());
        assertEquals(2L, resultat.get(0).getId());
    }

    @Test
    void renvoieUneListeVideQuandToutesLesSallesSontOccupees() {
        when(regles.dureeMaxMinutes()).thenReturn(240);
        when(salles.findByCapaciteGreaterThanEqual(2)).thenReturn(List.of(salle(1)));
        when(reservations.sallesOccupees(demain, dix, douze)).thenReturn(List.of(1L));
        assertTrue(service.rechercher(demain, dix, douze, 2).isEmpty());
    }

    @Test
    void refuseUneReservationPlusLongueQueLaDureeMaximale() {
        when(regles.dureeMaxMinutes()).thenReturn(240);
        assertThrows(BusinessException.class,
                () -> service.rechercher(demain, LocalTime.of(8, 0), LocalTime.of(14, 0), 2));
    }

    @Test
    void ecarteUneSalleTropProcheDUneAutreReservation() {
        when(regles.dureeMaxMinutes()).thenReturn(240);
        when(regles.battementMinutes()).thenReturn(15);
        when(salles.findByCapaciteGreaterThanEqual(2)).thenReturn(List.of(salle(1)));
        when(reservations.sallesOccupees(demain, LocalTime.of(9, 45), LocalTime.of(12, 15))).thenReturn(List.of(1L));
        assertTrue(service.rechercher(demain, dix, douze, 2).isEmpty());
    }
}
