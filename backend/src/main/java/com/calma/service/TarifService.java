package com.calma.service;

import com.calma.exception.BusinessException;
import com.calma.modele.Salle;
import com.calma.modele.TypeSalle;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalTime;
import org.springframework.stereotype.Service;

@Service
public class TarifService {

    /** tarif vaut "HEURE" ou "JOUR" : le tarif appliqué au final. */
    public record Prix(BigDecimal montant, long heures, String tarif) {}

    /** Toute heure commencée est due. Le tarif journalier s'applique s'il coûte moins cher que le total à l'heure. */
    public Prix calculer(Salle salle, LocalTime debut, LocalTime fin) {
        TypeSalle type = salle.getType();
        if (type.getTarifHeure() == null || type.getTarifJour() == null) {
            throw new BusinessException("Les tarifs de ce type de salle ne sont pas définis");
        }
        long minutes = Duration.between(debut, fin).toMinutes();
        long heures = (minutes + 59) / 60;
        BigDecimal totalHeures = type.getTarifHeure().multiply(BigDecimal.valueOf(heures));
        if (type.getTarifJour().compareTo(totalHeures) < 0) {
            return new Prix(type.getTarifJour(), heures, "JOUR");
        }
        return new Prix(totalHeures, heures, "HEURE");
    }
}
