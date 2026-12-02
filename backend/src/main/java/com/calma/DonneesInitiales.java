package com.calma;

import com.calma.modele.Role;
import com.calma.modele.Utilisateur;
import com.calma.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Données de test : un compte gérant (développement uniquement). */
@Component
@RequiredArgsConstructor
public class DonneesInitiales implements CommandLineRunner {
    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;

    @Override
    public void run(String... args) {
        if (!utilisateurs.existsByEmail("gerant@calma.tn")) {
            Utilisateur g = new Utilisateur();
            g.setNom("Gérant Calma");
            g.setEmail("gerant@calma.tn");
            g.setMotDePasse(encodeur.encode("Gerant123!"));
            g.setRole(Role.GERANT);
            utilisateurs.save(g);
        }
    }
}
