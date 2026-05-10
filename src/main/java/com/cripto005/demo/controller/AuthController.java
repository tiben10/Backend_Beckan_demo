package com.cripto005.demo.controller;

import com.cripto005.demo.security.TokenBlacklist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private TokenBlacklist tokenBlacklist;

    @Autowired
    private RestTemplate restTemplate;

    private static final String PROYECTO2_INVALIDAR = "http://localhost:8081/api/auth/invalidar";

    // GET /api/auth/verificar
    // El JwtFilter intercepta esta ruta: si el token expiró o está en blacklist → 401 automático
    // Si llega aquí, el token es válido
    @GetMapping("/verificar")
    public Map<String, String> verificar() {
        return Map.of("estado", "OK", "mensaje", "Token valido");
    }

    // POST /api/auth/logout
    // Header: Authorization: Bearer <token>
    @PostMapping("/logout")
    public Map<String, String> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Map.of("estado", "ERROR", "mensaje", "Token no proporcionado");
        }

        String token = authHeader.substring(7);

        // 1. Invalidar en blacklist local (demo)
        tokenBlacklist.invalidar(token);

        // 2. Propagar invalidación al proyecto-2
        try {
            restTemplate.postForObject(
                    PROYECTO2_INVALIDAR,
                    Map.of("token", token),
                    Map.class
            );
        } catch (Exception e) {
            System.err.println("Advertencia: no se pudo propagar logout a proyecto-2 -> " + e.getMessage());
        }

        return Map.of("estado", "OK", "mensaje", "Sesion cerrada correctamente");
    }
}
