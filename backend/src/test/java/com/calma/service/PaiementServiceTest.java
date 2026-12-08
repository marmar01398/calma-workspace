package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {
    @Mock PaiementRepository paiements;
    @Mock ReservationRepository reservations;
    @Mock UtilisateurRepository utilisateurs;
    @InjectMocks PaiementService service;

    private Reservation reservation(StatutReservation statut) {
        Reservation r = new Reservation();
        r.setId(7L);
        r.setStatut(statut);
        return r;
    }

    private Dto.PaiementForm formulaire(String montant) {
        return new Dto.PaiementForm(7L, new BigDecimal(montant), LocalDate.now());
    }

    @Test
    void enregistreLePaiementDUneReservationConfirmee() {
        when(reservations.findById(7L)).thenReturn(Optional.of(reservation(StatutReservation.CONFIRMEE)));
        when(utilisateurs.findByEmail("a@calma.tn")).thenReturn(Optional.of(new Utilisateur()));
        when(paiements.save(any())).thenAnswer(i -> i.getArgument(0));
        Paiement p = service.enregistrer("a@calma.tn", formulaire("10"));
        assertEquals(0, new BigDecimal("10").compareTo(p.getMontant()));
        assertEquals(7L, p.getReservation().getId());
    }

    @Test
    void refuseUnSecondPaiementPourLaMemeReservation() {
        when(reservations.findById(7L)).thenReturn(Optional.of(reservation(StatutReservation.CONFIRMEE)));
        when(paiements.existsByReservationId(7L)).thenReturn(true);
        BusinessException e = assertThrows(BusinessException.class, () -> service.enregistrer("a@calma.tn", formulaire("10")));
        assertEquals(HttpStatus.CONFLICT, e.getStatut());
        verify(paiements, never()).save(any());
    }

    @Test
    void refuseLePaiementDUneReservationAnnulee() {
        when(reservations.findById(7L)).thenReturn(Optional.of(reservation(StatutReservation.ANNULEE)));
        assertThrows(BusinessException.class, () -> service.enregistrer("a@calma.tn", formulaire("10")));
    }

    @Test
    void refuseUnMontantNul() {
        when(reservations.findById(7L)).thenReturn(Optional.of(reservation(StatutReservation.CONFIRMEE)));
        assertThrows(BusinessException.class, () -> service.enregistrer("a@calma.tn", formulaire("0")));
        verify(paiements, never()).save(any());
    }

    @Test
    void refuseUneReservationInconnue() {
        when(reservations.findById(7L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.enregistrer("a@calma.tn", formulaire("10")));
    }
}
