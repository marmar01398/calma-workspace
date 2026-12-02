package com.calma.service;

import static org.junit.jupiter.api.Assertions.*;

import com.calma.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private final JwtService jwt = new JwtService("une-cle-secrete-de-test-assez-longue-32o", 15);

    @Test
    void leJetonContientLEmailEtLeRole() {
        Claims c = jwt.lire(jwt.generer("a@b.c", "CLIENT"));
        assertEquals("a@b.c", c.getSubject());
        assertEquals("CLIENT", c.get("role", String.class));
    }

    @Test
    void refuseUnJetonModifie() {
        assertThrows(JwtException.class, () -> jwt.lire(jwt.generer("a@b.c", "CLIENT") + "x"));
    }
}
