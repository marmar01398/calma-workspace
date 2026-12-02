package com.calma.modele;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Utilisateur client;

    @ManyToOne(optional = false)
    private Salle salle;

    @Column(nullable = false)
    private LocalDate jour;

    @Column(nullable = false)
    private LocalTime debut;

    @Column(nullable = false)
    private LocalTime fin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeReservation type;

    private int nbParticipants;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    /** Prix enregistré à la confirmation (calcul prévu au Sprint 3, US5.2). */
    private BigDecimal prix;
}
