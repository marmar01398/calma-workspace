package com.calma.modele;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Un type de salle porte les deux tarifs (à l'heure et à la journée). */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class TypeSalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    private BigDecimal tarifHeure;
    private BigDecimal tarifJour;
}
