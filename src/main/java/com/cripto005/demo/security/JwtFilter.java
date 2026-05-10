package com.cripto005.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenBlacklist tokenBlacklist;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // Dejar pasar preflight OPTIONS
        if ("OPTIONS".equalsIgnoreCase(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Rutas públicas: no requieren token
        if (path.equals("/api/usuarios/login") || path.startsWith("/index") || path.startsWith("/principal")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"estado\":\"ERROR\",\"mensaje\":\"Token no proporcionado\"}");
            return;
        }

        String token = authHeader.substring(7);

        // ✅ Verificar blacklist antes de validar firma
        if (tokenBlacklist.estaInvalidado(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"estado\":\"ERROR\",\"mensaje\":\"Token invalidado por cierre de sesion\"}");
            return;
        }

        try {
            String username = jwtUtil.extraerUsername(token);

            if (!jwtUtil.validarToken(token, username)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"estado\":\"ERROR\",\"mensaje\":\"Token invalido o expirado\"}");
                return;
            }

            filterChain.doFilter(request, response);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"estado\":\"ERROR\",\"mensaje\":\"Token invalido o expirado\"}");
        }
    }
}
