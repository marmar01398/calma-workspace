package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.UtilisateurRepository;
import com.calma.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ConnexionTest {
    @Mock UtilisateurRepository utilisateurs;
    @Mock PasswordEncoder encodeur;
    @Mock JwtService jwt;
    @InjectMocks AuthService service;

    private Utilisateur gerant() {
        Utilisateur u = new Utilisateur();
        u.setEmail("g@calma.tn");
        u.setNom("Gérant");
        u.setMotDePasse("HASH");
        u.setRole(Role.GERANT);
        return u;
    }

    @Test
    void connecteAvecLesBonsIdentifiants() {
        when(utilisateurs.findByEmail("g@calma.tn")).thenReturn(Optional.of(gerant()));
        when(encodeur.matches("secret123", "HASH")).thenReturn(true);
        when(jwt.generer("g@calma.tn", "GERANT")).thenReturn("JETON");
        Dto.Session s = service.connecter(new Dto.Connexion("g@calma.tn", "secret123"));
        assertEquals("JETON", s.token());
        assertEquals(Role.GERANT, s.role());
    }

    @Test
    void refuseUnMauvaisMotDePasse() {
        when(utilisateurs.findByEmail("g@calma.tn")).thenReturn(Optional.of(gerant()));
        when(encodeur.matches("faux", "HASH")).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.connecter(new Dto.Connexion("g@calma.tn", "faux")));
    }

    @Test
    void leMessageEstLeMemePourUnEmailInconnuEtUnMauvaisMotDePasse() {
        when(utilisateurs.findByEmail("x@y.z")).thenReturn(Optional.empty());
        when(utilisateurs.findByEmail("g@calma.tn")).thenReturn(Optional.of(gerant()));
        when(encodeur.matches("faux", "HASH")).thenReturn(false);
        BusinessException inconnu = assertThrows(BusinessException.class,
                () -> service.connecter(new Dto.Connexion("x@y.z", "a")));
        BusinessException mauvais = assertThrows(BusinessException.class,
                () -> service.connecter(new Dto.Connexion("g@calma.tn", "faux")));
        assertEquals(inconnu.getMessage(), mauvais.getMessage());
    }
}
