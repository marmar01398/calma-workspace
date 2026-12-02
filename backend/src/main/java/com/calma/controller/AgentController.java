package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {
    private final AuthService auth;

    /** Seul le gérant peut créer les comptes des agents. */
    @PostMapping
    @PreAuthorize("hasRole('GERANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public Dto.UtilisateurVue creer(@Valid @RequestBody Dto.CreationAgent d) {
        return Dto.UtilisateurVue.de(auth.creerCompteAgent(d));
    }
}
