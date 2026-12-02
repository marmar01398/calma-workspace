package com.calma.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey cle;
    private final long minutes;

    public JwtService(@Value("${calma.jwt.secret}") String secret, @Value("${calma.jwt.minutes}") long minutes) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.minutes = minutes;
    }

    public String generer(String email, String role) {
        long maintenant = System.currentTimeMillis();
        return Jwts.builder().subject(email).claim("role", role)
                .issuedAt(new Date(maintenant)).expiration(new Date(maintenant + minutes * 60_000))
                .signWith(cle).compact();
    }

    /** Lève une JwtException si le jeton est invalide ou expiré. */
    public Claims lire(String jeton) {
        return Jwts.parser().verifyWith(cle).build().parseSignedClaims(jeton).getPayload();
    }
}
