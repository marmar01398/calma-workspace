package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class InscriptionTest {
    @Mock UtilisateurRepository utilisateurs;
    @Mock PasswordEncoder encodeur;
    @InjectMocks AuthService service;

    private Dto.Inscription demande() {
        return new Dto.Inscription("Sami", "Sami@Mail.com", "motdepasse1", Profil.ETUDIANT);
    }

    @Test
    void refuseUnEmailDejaUtilise() {
        when(utilisateurs.existsByEmail("sami@mail.com")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.inscrireClient(demande()));
        verify(utilisateurs, never()).save(any());
    }

    @Test
    void creeUnCompteClientAvecMotDePasseHache() {
        when(encodeur.encode("motdepasse1")).thenReturn("HASH");
        when(utilisateurs.save(any())).thenAnswer(i -> i.getArgument(0));
        Utilisateur u = service.inscrireClient(demande());
        assertEquals("HASH", u.getMotDePasse());
        assertEquals(Role.CLIENT, u.getRole());
        assertEquals("sami@mail.com", u.getEmail());
    }
}
