package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.TypeSalle;
import com.calma.repository.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TarifsTest {
    @Mock SalleRepository salles;
    @Mock TypeSalleRepository types;
    @Mock ReservationRepository reservations;
    @InjectMocks SalleService service;

    @Test
    void modifieLesDeuxTarifsDUnType() {
        when(types.findById(1L)).thenReturn(Optional.of(new TypeSalle()));
        when(types.save(any())).thenAnswer(i -> i.getArgument(0));
        TypeSalle t = service.modifierTarifs(1L, new Dto.TarifsForm(new BigDecimal("6"), new BigDecimal("35")));
        assertEquals(new BigDecimal("6"), t.getTarifHeure());
        assertEquals(new BigDecimal("35"), t.getTarifJour());
    }

    @Test
    void refuseUnPrixNulOuNegatif() {
        assertThrows(BusinessException.class,
                () -> service.modifierTarifs(1L, new Dto.TarifsForm(BigDecimal.ZERO, new BigDecimal("35"))));
        assertThrows(BusinessException.class,
                () -> service.modifierTarifs(1L, new Dto.TarifsForm(new BigDecimal("6"), new BigDecimal("-1"))));
        verify(types, never()).save(any());
    }
}
