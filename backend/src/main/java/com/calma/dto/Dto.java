package com.calma.dto;

import com.calma.modele.*;
import jakarta.validation.constraints.*;
import java.time.*;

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
}
