package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.modele.ReglesReservation;
import com.calma.service.ReglesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/regles")
@RequiredArgsConstructor
public class ReglesController {
    private final ReglesService service;

    @GetMapping
    public ReglesReservation lire() {
        return service.get();
    }

    @PutMapping
    @PreAuthorize("hasRole('GERANT')")
    public ReglesReservation modifier(@Valid @RequestBody Dto.ReglesForm f) {
        return service.modifier(f);
    }
}
