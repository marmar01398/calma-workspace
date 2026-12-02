package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public Dto.UtilisateurVue inscription(@Valid @RequestBody Dto.Inscription d) {
        return Dto.UtilisateurVue.de(auth.inscrireClient(d));
    }

    @PostMapping("/connexion")
    public Dto.Session connexion(@Valid @RequestBody Dto.Connexion d) {
        return auth.connecter(d);
    }
}
