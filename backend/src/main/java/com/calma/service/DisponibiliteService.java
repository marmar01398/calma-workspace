package com.calma.service;

import com.calma.exception.BusinessException;
import com.calma.modele.Salle;
import com.calma.repository.ReservationRepository;
import com.calma.repository.SalleRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DisponibiliteService {
    // Heures d'ouverture fixes pour l'instant ; elles seront configurables avec ReglesReservation (US4.4)
    static final LocalTime OUVERTURE = LocalTime.of(8, 0);
    static final LocalTime FERMETURE = LocalTime.of(20, 0);

    private final SalleRepository salles;
    private final ReservationRepository reservations;

    /** Refuse un créneau incohérent, passé ou hors des heures d'ouverture. */
    public void verifierCreneau(LocalDate jour, LocalTime debut, LocalTime fin) {
        if (!debut.isBefore(fin)) {
            throw new BusinessException("L'heure de fin doit être après l'heure de début");
        }
        if (debut.isBefore(OUVERTURE) || fin.isAfter(FERMETURE)) {
            throw new BusinessException("Le centre est ouvert de " + OUVERTURE + " à " + FERMETURE);
        }
        if (LocalDateTime.of(jour, debut).isBefore(LocalDateTime.now())) {
            throw new BusinessException("Le créneau demandé est déjà passé");
        }
    }

    /** Salles libres pendant tout le créneau et assez grandes pour le nombre de personnes. */
    public List<Salle> rechercher(LocalDate jour, LocalTime debut, LocalTime fin, int nbPersonnes) {
        if (nbPersonnes < 1) {
            throw new BusinessException("Le nombre de personnes doit être au moins 1");
        }
        verifierCreneau(jour, debut, fin);
        Set<Long> occupees = new HashSet<>(reservations.sallesOccupees(jour, debut, fin));
        return salles.findByCapaciteGreaterThanEqual(nbPersonnes).stream()
                .filter(s -> !occupees.contains(s.getId()))
                .toList();
    }

    public boolean estLibre(Long salleId, LocalDate jour, LocalTime debut, LocalTime fin) {
        return !reservations.sallesOccupees(jour, debut, fin).contains(salleId);
    }
}
