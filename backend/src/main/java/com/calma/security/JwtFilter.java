package com.calma.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chaine)
            throws ServletException, IOException {
        String entete = req.getHeader("Authorization");
        if (entete != null && entete.startsWith("Bearer ")) {
            try {
                Claims c = jwt.lire(entete.substring(7));
                String role = c.get("role", String.class);
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                        c.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
                // Jeton renouvelé à chaque requête : la session ne se ferme qu'après une période d'inactivité
                res.setHeader("X-New-Token", jwt.generer(c.getSubject(), role));
            } catch (JwtException | IllegalArgumentException e) {
                // jeton invalide ou expiré : la requête reste anonyme et sera refusée (401)
            }
        }
        chaine.doFilter(req, res);
    }
}
