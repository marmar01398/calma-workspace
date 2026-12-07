package com.calma.repository;

import com.calma.modele.Reservation;
import com.calma.modele.StatutReservation;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsBySalleIdAndStatutAndJourGreaterThanEqual(Long salleId, StatutReservation statut, LocalDate jour);

    /** Identifiants des salles ayant une réservation confirmée qui chevauche le créneau. */
    @Query("select r.salle.id from Reservation r where r.jour = :jour "
            + "and r.statut = com.calma.modele.StatutReservation.CONFIRMEE "
            + "and r.debut < :fin and r.fin > :debut")
    List<Long> sallesOccupees(@Param("jour") LocalDate jour, @Param("debut") LocalTime debut, @Param("fin") LocalTime fin);

    List<Reservation> findByClientEmailOrderByJourDescDebutDesc(String email);

    /** Réservations confirmées qui n'ont pas encore été payées, de la plus ancienne à la plus récente. */
    @Query("select r from Reservation r where r.statut = com.calma.modele.StatutReservation.CONFIRMEE "
            + "and not exists (select p from Paiement p where p.reservation = r) order by r.jour, r.debut")
    List<Reservation> aEncaisser();

    List<Reservation> findByJourAndStatutOrderByDebutAsc(LocalDate jour, StatutReservation statut);
}
