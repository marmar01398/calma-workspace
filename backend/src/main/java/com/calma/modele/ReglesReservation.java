package com.calma.modele;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Règles de réservation fixées par le gérant. Une seule ligne, d'identifiant 1. */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReglesReservation {
    @Id
    private Long id;

    @Column(nullable = false)
    private int dureeMaxMinutes;

    /** Temps à laisser libre avant et après chaque réservation d'une même salle. */
    @Column(nullable = false)
    private int battementMinutes;
}
