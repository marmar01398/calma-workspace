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
public class ReservationService {
    private final ReservationRepository reservations;
    private final SalleRepository salles;
    private final UtilisateurRepository utilisateurs;
    private final DisponibiliteService disponibilites;

    @Transactional
    public Reservation reserver(String email, Dto.ReservationForm f) {
        disponibilites.verifierCreneau(f.jour(), f.debut(), f.fin());
        Utilisateur client = utilisateurs.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.UNAUTHORIZED));
        Salle salle = salles.findByIdForUpdate(f.salleId())
                .orElseThrow(() -> new BusinessException("Salle introuvable", HttpStatus.NOT_FOUND));
        int nb = f.type().groupe() ? participants(f) : 1;
        if (nb > salle.getCapacite()) {
            throw new BusinessException("La salle est trop petite pour " + nb + " participants");
        }
        if (!disponibilites.estLibre(salle.getId(), f.jour(), f.debut(), f.fin())) {
            throw new BusinessException(
                    "Ce créneau est déjà réservé, ou trop proche d'une autre réservation, dans cette salle. Choisissez un autre créneau ou une autre salle.",
                    HttpStatus.CONFLICT);
        }
        Reservation r = new Reservation();
        r.setClient(client);
        r.setSalle(salle);
        r.setJour(f.jour());
        r.setDebut(f.debut());
        r.setFin(f.fin());
        r.setType(f.type());
        r.setNbParticipants(nb);
        r.setStatut(StatutReservation.CONFIRMEE);
        return reservations.save(r);
    }

    public List<Reservation> listerParClient(String email) {
        return reservations.findByClientEmailOrderByJourDescDebutDesc(email);
    }

    private int participants(Dto.ReservationForm f) {
        if (f.nbParticipants() == null || f.nbParticipants() < 2) {
            throw new BusinessException("Indiquez le nombre de participants (au moins 2)");
        }
        return f.nbParticipants();
    }
}
