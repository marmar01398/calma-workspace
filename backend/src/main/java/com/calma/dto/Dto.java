package com.calma.dto;

import com.calma.modele.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;

public class Dto {
    public record Inscription(@NotBlank String nom, @Email @NotBlank String email,
                              @NotBlank @Size(min = 8) String motDePasse, @NotNull Profil profil) {}

    public record UtilisateurVue(Long id, String nom, String email, Role role, Profil profil) {
        public static UtilisateurVue de(Utilisateur u) {
            return new UtilisateurVue(u.getId(), u.getNom(), u.getEmail(), u.getRole(), u.getProfil());
        }
    }

    public record Connexion(@NotBlank String email, @NotBlank String motDePasse) {}

    public record Session(String token, Role role, String nom) {}

    public record ProfilForm(@NotNull Profil profil) {}

    public record CreationAgent(@NotBlank String nom, @Email @NotBlank String email,
                                @NotBlank @Size(min = 8) String motDePasse, @NotNull Role role) {}

    public record SalleForm(@NotBlank String nom, @Positive int capacite, @NotNull Long typeId, String equipements) {}

    public record ReservationForm(@NotNull Long salleId, @NotNull LocalDate jour, @NotNull LocalTime debut,
                                  @NotNull LocalTime fin, @NotNull TypeReservation type, Integer nbParticipants) {}

    public record ReservationVue(Long id, String salle, LocalDate jour, LocalTime debut, LocalTime fin,
                                 TypeReservation type, int nbParticipants, StatutReservation statut, BigDecimal prix) {
        public static ReservationVue de(Reservation r) {
            return new ReservationVue(r.getId(), r.getSalle().getNom(), r.getJour(), r.getDebut(), r.getFin(),
                    r.getType(), r.getNbParticipants(), r.getStatut(), r.getPrix());
        }
    }

    public record ReglesForm(@Positive int dureeMaxMinutes, @Positive int battementMinutes) {}

    public record TarifsForm(@NotNull @Positive BigDecimal tarifHeure, @NotNull @Positive BigDecimal tarifJour) {}

    public record PaiementForm(@NotNull Long reservationId, @NotNull @Positive BigDecimal montant,
                               @NotNull LocalDate datePaiement) {}

    public record Recu(String numero, String client, String salle, LocalDate jour, LocalTime debut, LocalTime fin,
                       BigDecimal montant, LocalDate datePaiement) {
        public static Recu de(Paiement p) {
            Reservation r = p.getReservation();
            return new Recu(String.format("REC-%06d", p.getId()), r.getClient().getNom(), r.getSalle().getNom(),
                    r.getJour(), r.getDebut(), r.getFin(), p.getMontant(), p.getDatePaiement());
        }
    }

    public record ReservationAgentVue(Long id, String client, String salle, LocalDate jour, LocalTime debut,
                                      LocalTime fin, TypeReservation type, int nbParticipants, BigDecimal prix,
                                      boolean paye) {
        public static ReservationAgentVue de(Reservation r, boolean paye) {
            return new ReservationAgentVue(r.getId(), r.getClient().getNom(), r.getSalle().getNom(), r.getJour(),
                    r.getDebut(), r.getFin(), r.getType(), r.getNbParticipants(), r.getPrix(), paye);
        }
    }
}
