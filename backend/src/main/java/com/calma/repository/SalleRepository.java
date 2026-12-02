package com.calma.repository;

import com.calma.modele.Salle;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    boolean existsByNom(String nom);

    boolean existsByNomAndIdNot(String nom, Long id);

    List<Salle> findByCapaciteGreaterThanEqual(int capacite);

    /** Verrouille la ligne de la salle jusqu'à la fin de la transaction : les réservations d'une même salle passent l'une après l'autre. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Salle s where s.id = :id")
    Optional<Salle> findByIdForUpdate(@Param("id") Long id);
}
