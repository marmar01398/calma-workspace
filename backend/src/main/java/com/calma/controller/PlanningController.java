package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.service.PlanningService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/planning")
@RequiredArgsConstructor
public class PlanningController {
    private final PlanningService service;

    /** Planning du jour demandé, ou d'aujourd'hui par défaut. */
    @GetMapping
    @PreAuthorize("hasAnyRole('AGENT_SUIVI', 'GERANT')")
    public List<Dto.ReservationAgentVue> planning(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour) {
        return service.duJour(jour != null ? jour : LocalDate.now());
    }
}
