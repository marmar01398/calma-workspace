package com.calma;

import com.calma.modele.Salle;
import com.calma.modele.TypeSalle;
import com.calma.repository.SalleRepository;
import com.calma.repository.TypeSalleRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Données de test : types de salle avec leurs tarifs (en dinars) et quelques salles. */
@Component
@RequiredArgsConstructor
public class DonneesSalles implements CommandLineRunner {
    private final TypeSalleRepository types;
    private final SalleRepository salles;

    @Override
    public void run(String... args) {
        if (types.count() > 0) return;
        TypeSalle individuelle = type("Individuelle", "5", "30");
        TypeSalle reunion = type("Réunion", "12", "80");
        TypeSalle formation = type("Formation", "20", "120");
        salle("Salle Zitouna", 2, individuelle, "Prises, lampe de bureau");
        salle("Salle Carthage", 8, reunion, "Table de réunion, écran");
        salle("Salle Dougga", 6, reunion, "Tableau blanc");
        salle("Salle Hannibal", 20, formation, "Vidéoprojecteur, tableau blanc");
    }

    private TypeSalle type(String nom, String heure, String jour) {
        TypeSalle t = new TypeSalle();
        t.setNom(nom);
        t.setTarifHeure(new BigDecimal(heure));
        t.setTarifJour(new BigDecimal(jour));
        return types.save(t);
    }

    private void salle(String nom, int capacite, TypeSalle type, String equipements) {
        Salle s = new Salle();
        s.setNom(nom);
        s.setCapacite(capacite);
        s.setType(type);
        s.setEquipements(equipements);
        salles.save(s);
    }
}
