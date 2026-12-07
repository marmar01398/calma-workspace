package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.service.PaiementService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Seuls l'agent de paiement et le gérant peuvent enregistrer un paiement. */
@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('AGENT_PAIEMENT', 'GERANT')")
public class PaiementController {
    private final PaiementService service;

    @GetMapping("/a-payer")
    public List<Dto.ReservationAgentVue> aPayer() {
        return service.aEncaisser();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dto.Recu enregistrer(Authentication a, @Valid @RequestBody Dto.PaiementForm f) {
        return Dto.Recu.de(service.enregistrer(a.getName(), f));
    }

    @GetMapping("/{reservationId}/recu")
    public Dto.Recu recu(@PathVariable Long reservationId) {
        return Dto.Recu.de(service.recu(reservationId));
    }
}
