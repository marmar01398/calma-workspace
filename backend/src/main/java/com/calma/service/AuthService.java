package com.calma.service;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.UtilisateurRepository;
import com.calma.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;
    private final JwtService jwt;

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

    public Dto.Session connecter(Dto.Connexion d) {
        // même message pour un email inconnu et pour un mauvais mot de passe
        Utilisateur u = utilisateurs.findByEmail(d.email().trim().toLowerCase())
                .filter(x -> encodeur.matches(d.motDePasse(), x.getMotDePasse()))
                .orElseThrow(() -> new BusinessException("Email ou mot de passe incorrect", HttpStatus.UNAUTHORIZED));
        return new Dto.Session(jwt.generer(u.getEmail(), u.getRole().name()), u.getRole(), u.getNom());
    }

    public Utilisateur modifierProfil(String email, Profil profil) {
        Utilisateur u = utilisateurs.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.NOT_FOUND));
        u.setProfil(profil);
        return utilisateurs.save(u);
    }

    public Utilisateur creerCompteAgent(Dto.CreationAgent d) {
        if (d.role() != Role.AGENT_SUIVI && d.role() != Role.AGENT_PAIEMENT) {
            throw new BusinessException("Le rôle doit être agent de suivi ou agent de paiement");
        }
        return creer(d.nom(), d.email(), d.motDePasse(), d.role(), null);
    }
}
