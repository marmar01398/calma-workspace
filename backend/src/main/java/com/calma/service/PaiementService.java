package com.calma.service;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaiementService {
    private final PaiementRepository paiements;
    private final ReservationRepository reservations;
    private final UtilisateurRepository utilisateurs;

    @Transactional
    public Paiement enregistrer(String emailAgent, Dto.PaiementForm f) {
        Reservation r = reservations.findById(f.reservationId())
                .orElseThrow(() -> new BusinessException("Réservation introuvable", HttpStatus.NOT_FOUND));
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessException("Seule une réservation confirmée peut être payée");
        }
        if (paiements.existsByReservationId(r.getId())) {
            throw new BusinessException("Cette réservation a déjà été payée", HttpStatus.CONFLICT);
        }
        if (f.montant().signum() <= 0) {
            throw new BusinessException("Le montant doit être positif");
        }
        Utilisateur agent = utilisateurs.findByEmail(emailAgent)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.UNAUTHORIZED));
        Paiement p = new Paiement();
        p.setReservation(r);
        p.setMontant(f.montant());
        p.setDatePaiement(f.datePaiement());
        p.setAgent(agent);
        return paiements.save(p);
    }

    public Paiement recu(Long reservationId) {
        return paiements.findByReservationId(reservationId)
                .orElseThrow(() -> new BusinessException("Aucun paiement pour cette réservation", HttpStatus.NOT_FOUND));
    }

    public List<Dto.ReservationAgentVue> aEncaisser() {
        return reservations.aEncaisser().stream().map(r -> Dto.ReservationAgentVue.de(r, false)).toList();
    }
}
