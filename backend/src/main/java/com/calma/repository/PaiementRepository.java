package com.calma.repository;

import com.calma.modele.Paiement;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    boolean existsByReservationId(Long reservationId);

    Optional<Paiement> findByReservationId(Long reservationId);

    @Query("select p.reservation.id from Paiement p where p.reservation.id in :ids")
    List<Long> reservationsPayees(@Param("ids") Collection<Long> ids);
}
