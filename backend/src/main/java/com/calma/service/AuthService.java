package com.calma.service;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;

    public Utilisateur inscrireClient(Dto.Inscription d) {
        return creer(d.nom(), d.email(), d.motDePasse(), Role.CLIENT, d.profil());
    }

    Utilisateur creer(String nom, String email, String motDePasse, Role role, Profil profil) {
        String mail = email.trim().toLowerCase();
        if (utilisateurs.existsByEmail(mail)) {
            throw new BusinessException("Cet email est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(nom.trim());
        u.setEmail(mail);
        u.setMotDePasse(encodeur.encode(motDePasse));
        u.setRole(role);
        u.setProfil(profil);
        return utilisateurs.save(u);
    }
}
