package com.calma.controller;

import com.calma.dto.Dto;
import com.calma.modele.Salle;
import com.calma.modele.TypeSalle;
import com.calma.service.SalleService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salles")
@RequiredArgsConstructor
public class SalleController {
    private final SalleService service;

    @GetMapping
    public List<Salle> lister() {
        return service.lister();
    }

    @GetMapping("/types")
    public List<TypeSalle> types() {
        return service.types();
    }

    @PostMapping
    @PreAuthorize("hasRole('GERANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public Salle ajouter(@Valid @RequestBody Dto.SalleForm f) {
        return service.ajouter(f);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GERANT')")
    public Salle modifier(@PathVariable Long id, @Valid @RequestBody Dto.SalleForm f) {
        return service.modifier(id, f);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GERANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PutMapping("/types/{id}/tarifs")
    @PreAuthorize("hasRole('GERANT')")
    public TypeSalle modifierTarifs(@PathVariable Long id, @Valid @RequestBody Dto.TarifsForm f) {
        return service.modifierTarifs(id, f);
    }
}
