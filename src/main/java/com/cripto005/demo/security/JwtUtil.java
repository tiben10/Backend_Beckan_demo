package com.cripto005.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    // 🔐 CLAVE SECRETA (mínimo 256 bits)
    private final String SECRET_KEY = "MI_CLAVE_SUPER_SECRETA_2026_CAMBIAR_EN_PRODUCCION";

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    // ✅ Generar token — expira en 30 segundos
    public String generarToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 30)) // 30 segundos
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ✅ Obtener username
    public String extraerUsername(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    // ✅ Obtener fecha de expiración
    public Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    // 🔧 Método genérico
    public <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodosLosClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extraerTodosLosClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ✅ Verificar si expiró
    public boolean estaExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }

    // ✅ Validar token
    public boolean validarToken(String token, String username) {
        final String user = extraerUsername(token);
        return (user.equals(username) && !estaExpirado(token));
    }
}
