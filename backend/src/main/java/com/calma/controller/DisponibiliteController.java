package com.calma.controller;

import com.calma.modele.Salle;
import com.calma.service.DisponibiliteService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/disponibilites")
@RequiredArgsConstructor
public class DisponibiliteController {
    private final DisponibiliteService service;

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public List<Salle> rechercher(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime fin,
            @RequestParam int nb) {
        return service.rechercher(jour, debut, fin, nb);
    }
}
