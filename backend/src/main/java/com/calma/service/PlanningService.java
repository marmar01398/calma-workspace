package com.calma.service;

import com.calma.dto.Dto;
import com.calma.modele.Reservation;
import com.calma.modele.StatutReservation;
import com.calma.repository.PaiementRepository;
import com.calma.repository.ReservationRepository;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlanningService {
    private final ReservationRepository reservations;
    private final PaiementRepository paiements;

    /** Réservations confirmées du jour, classées par heure de début, avec l'état du paiement. */
    public List<Dto.ReservationAgentVue> duJour(LocalDate jour) {
        List<Reservation> liste = reservations.findByJourAndStatutOrderByDebutAsc(jour, StatutReservation.CONFIRMEE);
        if (liste.isEmpty()) {
            return List.of();
        }
        Set<Long> payees = new HashSet<>(paiements.reservationsPayees(liste.stream().map(Reservation::getId).toList()));
        return liste.stream().map(r -> Dto.ReservationAgentVue.de(r, payees.contains(r.getId()))).toList();
    }
}
