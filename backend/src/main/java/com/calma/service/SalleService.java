package com.calma.service;

import com.calma.dto.Dto;
import com.calma.exception.BusinessException;
import com.calma.modele.*;
import com.calma.repository.*;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SalleService {
    private final SalleRepository salles;
    private final TypeSalleRepository types;
    private final ReservationRepository reservations;

    public List<Salle> lister() {
        return salles.findAll(Sort.by("nom"));
    }

    public List<TypeSalle> types() {
        return types.findAll();
    }

    @Transactional
    public Salle ajouter(Dto.SalleForm f) {
        return salles.save(remplir(new Salle(), f));
    }

    @Transactional
    public Salle modifier(Long id, Dto.SalleForm f) {
        return salles.save(remplir(trouver(id), f));
    }

    @Transactional
    public void supprimer(Long id) {
        Salle s = trouver(id);
        if (reservations.existsBySalleIdAndStatutAndJourGreaterThanEqual(id, StatutReservation.CONFIRMEE, LocalDate.now())) {
            throw new BusinessException("Impossible de supprimer une salle qui a une réservation à venir");
        }
        salles.delete(s);
    }

    private Salle trouver(Long id) {
        return salles.findById(id).orElseThrow(() -> new BusinessException("Salle introuvable", HttpStatus.NOT_FOUND));
    }

    private Salle remplir(Salle s, Dto.SalleForm f) {
        if (f.capacite() <= 0) {
            throw new BusinessException("La capacité doit être positive");
        }
        String nom = f.nom().trim();
        boolean pris = s.getId() == null ? salles.existsByNom(nom) : salles.existsByNomAndIdNot(nom, s.getId());
        if (pris) {
            throw new BusinessException("Ce nom de salle est déjà utilisé");
        }
        s.setNom(nom);
        s.setCapacite(f.capacite());
        s.setEquipements(f.equipements());
        s.setType(types.findById(f.typeId()).orElseThrow(() -> new BusinessException("Type de salle introuvable")));
        return s;
    }

    /** Le prix d'une réservation est enregistré à sa confirmation : changer les tarifs ne modifie pas les anciennes. */
    @Transactional
    public TypeSalle modifierTarifs(Long typeId, Dto.TarifsForm f) {
        if (f.tarifHeure().signum() <= 0 || f.tarifJour().signum() <= 0) {
            throw new BusinessException("Les prix doivent être positifs");
        }
        TypeSalle t = types.findById(typeId)
                .orElseThrow(() -> new BusinessException("Type de salle introuvable", HttpStatus.NOT_FOUND));
        t.setTarifHeure(f.tarifHeure());
        t.setTarifJour(f.tarifJour());
        return types.save(t);
    }
}
