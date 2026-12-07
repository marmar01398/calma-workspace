package com.calma.repository;

import com.calma.modele.ReglesReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReglesRepository extends JpaRepository<ReglesReservation, Long> {
}
