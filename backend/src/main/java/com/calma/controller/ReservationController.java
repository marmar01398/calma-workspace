package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.service.ReservationService;
import com.calma.service.TarifService;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService service;

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public Dto.ReservationVue reserver(Authentication a, @Valid @RequestBody Dto.ReservationForm f) {
        return Dto.ReservationVue.de(service.reserver(a.getName(), f));
    }

    @GetMapping("/mes")
    @PreAuthorize("hasRole('CLIENT')")
    public List<Dto.ReservationVue> mesReservations(Authentication a) {
        return service.listerParClient(a.getName()).stream().map(Dto.ReservationVue::de).toList();
    }

    @GetMapping("/prix")
    @PreAuthorize("hasRole('CLIENT')")
    public TarifService.Prix prix(
            @RequestParam Long salleId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime fin) {
        return service.previsualiser(salleId, jour, debut, fin);
    }
}
