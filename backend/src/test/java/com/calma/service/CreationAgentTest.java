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
class CreationAgentTest {
    @Mock UtilisateurRepository utilisateurs;
    @Mock PasswordEncoder encodeur;
    @InjectMocks AuthService service;

    @Test
    void refuseUnRoleQuiNEstPasUnAgent() {
        var d = new Dto.CreationAgent("Ali", "ali@calma.tn", "motdepasse1", Role.CLIENT);
        assertThrows(BusinessException.class, () -> service.creerCompteAgent(d));
        verify(utilisateurs, never()).save(any());
    }

    @Test
    void creeUnAgentDePaiementSansProfil() {
        when(encodeur.encode("motdepasse1")).thenReturn("HASH");
        when(utilisateurs.save(any())).thenAnswer(i -> i.getArgument(0));
        Utilisateur u = service.creerCompteAgent(new Dto.CreationAgent("Ali", "ali@calma.tn", "motdepasse1", Role.AGENT_PAIEMENT));
        assertEquals(Role.AGENT_PAIEMENT, u.getRole());
        assertNull(u.getProfil());
    }

    @Test
    void refuseUnEmailDejaUtilise() {
        when(utilisateurs.existsByEmail("ali@calma.tn")).thenReturn(true);
        var d = new Dto.CreationAgent("Ali", "ali@calma.tn", "motdepasse1", Role.AGENT_SUIVI);
        assertThrows(BusinessException.class, () -> service.creerCompteAgent(d));
    }
}
