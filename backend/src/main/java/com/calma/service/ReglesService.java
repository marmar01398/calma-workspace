package com.calma.service;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.ReglesReservation;
import com.calma.repository.ReglesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReglesService {
    private static final long ID = 1L;
    private final ReglesRepository regles;

    /** Valeurs par défaut au premier accès : 4 heures au maximum et 15 minutes entre deux réservations. */
    public ReglesReservation get() {
        return regles.findById(ID).orElseGet(() -> regles.save(new ReglesReservation(ID, 240, 15)));
    }

    @Transactional
    public ReglesReservation modifier(Dto.ReglesForm f) {
        if (f.dureeMaxMinutes() <= 0 || f.battementMinutes() <= 0) {
            throw new BusinessException("Les valeurs doivent être positives");
        }
        ReglesReservation r = get();
        r.setDureeMaxMinutes(f.dureeMaxMinutes());
        r.setBattementMinutes(f.battementMinutes());
        return regles.save(r);
    }

    public int dureeMaxMinutes() {
        return get().getDureeMaxMinutes();
    }

    public int battementMinutes() {
        return get().getBattementMinutes();
    }
}
