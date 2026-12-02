package com.calma.repository;

import com.calma.modele.Salle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    boolean existsByNom(String nom);

    boolean existsByNomAndIdNot(String nom, Long id);

    List<Salle> findByCapaciteGreaterThanEqual(int capacite);
}
