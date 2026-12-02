package com.calma.repository;

import com.calma.modele.Salle;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    boolean existsByNom(String nom);

    boolean existsByNomAndIdNot(String nom, Long id);

    List<Salle> findByCapaciteGreaterThanEqual(int capacite);

    /** Verrouille la ligne de la salle jusqu'à la fin de la transaction (US4.3). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Salle s where s.id = :id")
    Optional<Salle> findByIdForUpdate(@Param("id") Long id);
}
