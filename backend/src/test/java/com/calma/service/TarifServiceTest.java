package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;

import com.calma.exception.BusinessException;
import com.calma.modele.Salle;
import com.calma.modele.TypeSalle;
import java.math.BigDecimal;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class TarifServiceTest {
    private final TarifService service = new TarifService();

    private Salle salle(String heure, String jour) {
        TypeSalle t = new TypeSalle();
        if (heure != null) t.setTarifHeure(new BigDecimal(heure));
        if (jour != null) t.setTarifJour(new BigDecimal(jour));
        Salle s = new Salle();
        s.setType(t);
        return s;
    }

    private LocalTime h(int heure, int minute) {
        return LocalTime.of(heure, minute);
    }

    @Test
    void facturaALHeureQuandCEstMoinsCher() {
        TarifService.Prix p = service.calculer(salle("5", "30"), h(10, 0), h(12, 0));
        assertEquals(0, new BigDecimal("10").compareTo(p.montant()));
        assertEquals("HEURE", p.tarif());
    }

    @Test
    void appliqueLeTarifJournalierQuandIlCouteMoinsCher() {
        TarifService.Prix p = service.calculer(salle("5", "30"), h(8, 0), h(16, 0));
        assertEquals(0, new BigDecimal("30").compareTo(p.montant()));
        assertEquals("JOUR", p.tarif());
    }

    @Test
    void garderLeTarifHoraireEnCasDEgalite() {
        assertEquals("HEURE", service.calculer(salle("5", "30"), h(9, 0), h(15, 0)).tarif());
    }

    @Test
    void touteHeureCommenceeEstDue() {
        TarifService.Prix p = service.calculer(salle("5", "30"), h(10, 0), h(11, 30));
        assertEquals(2, p.heures());
        assertEquals(0, new BigDecimal("10").compareTo(p.montant()));
    }

    @Test
    void refuseUnTypeSansTarifs() {
        assertThrows(BusinessException.class, () -> service.calculer(salle(null, null), h(10, 0), h(11, 0)));
    }
}
