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
}
