package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.*;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SalleServiceTest {
    @Mock SalleRepository salles;
    @Mock TypeSalleRepository types;
    @Mock ReservationRepository reservations;
    @InjectMocks SalleService service;

    @Test
    void refuseUnNomDejaUtilise() {
        when(salles.existsByNom("Salle A")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.ajouter(new Dto.SalleForm("Salle A", 4, 1L, null)));
        verify(salles, never()).save(any());
    }

    @Test
    void refuseUneCapaciteNulle() {
        assertThrows(BusinessException.class, () -> service.ajouter(new Dto.SalleForm("Salle B", 0, 1L, null)));
    }

    @Test
    void ajouteUneSalleValide() {
        TypeSalle type = new TypeSalle();
        when(types.findById(1L)).thenReturn(Optional.of(type));
        when(salles.save(any())).thenAnswer(i -> i.getArgument(0));
        Salle s = service.ajouter(new Dto.SalleForm(" Salle C ", 4, 1L, "Tableau"));
        assertEquals("Salle C", s.getNom());
        assertEquals(4, s.getCapacite());
        assertSame(type, s.getType());
    }

    @Test
    void refuseLaSuppressionAvecUneReservationAVenir() {
        when(salles.findById(1L)).thenReturn(Optional.of(new Salle()));
        when(reservations.existsBySalleIdAndStatutAndJourGreaterThanEqual(
                eq(1L), eq(StatutReservation.CONFIRMEE), any(LocalDate.class))).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.supprimer(1L));
        verify(salles, never()).delete(any());
    }

    @Test
    void supprimeUneSalleSansReservationAVenir() {
        Salle s = new Salle();
        when(salles.findById(1L)).thenReturn(Optional.of(s));
        service.supprimer(1L);
        verify(salles).delete(s);
    }
}
