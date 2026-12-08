package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.ReglesReservation;
import com.calma.repository.ReglesRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReglesServiceTest {
    @Mock ReglesRepository repo;
    @InjectMocks ReglesService service;

    @Test
    void creeLesReglesParDefautAuPremierAcces() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals(240, service.dureeMaxMinutes());
    }

    @Test
    void refuseUneValeurNulleOuNegative() {
        assertThrows(BusinessException.class, () -> service.modifier(new Dto.ReglesForm(0, 15)));
        assertThrows(BusinessException.class, () -> service.modifier(new Dto.ReglesForm(120, -5)));
        verify(repo, never()).save(any());
    }

    @Test
    void modifieLesDeuxDurees() {
        when(repo.findById(1L)).thenReturn(Optional.of(new ReglesReservation(1L, 240, 15)));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        ReglesReservation r = service.modifier(new Dto.ReglesForm(120, 30));
        assertEquals(120, r.getDureeMaxMinutes());
        assertEquals(30, r.getBattementMinutes());
    }
}
