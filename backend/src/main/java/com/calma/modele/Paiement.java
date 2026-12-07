package com.calma.modele;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Paiement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Un seul paiement par réservation : la contrainte d'unicité l'impose aussi en base. */
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    private Reservation reservation;

    @Column(nullable = false)
    private BigDecimal montant;

    @Column(nullable = false)
    private LocalDate datePaiement;

    @ManyToOne(optional = false)
    private Utilisateur agent;
}
