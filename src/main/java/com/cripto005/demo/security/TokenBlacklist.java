package com.cripto005.demo.security;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Component
public class TokenBlacklist {

    // Set sincronizado para acceso concurrente seguro
    private final Set<String> tokensInvalidados = Collections.synchronizedSet(new HashSet<>());

    public void invalidar(String token) {
        tokensInvalidados.add(token);
    }

    public boolean estaInvalidado(String token) {
        return tokensInvalidados.contains(token);
    }
}
