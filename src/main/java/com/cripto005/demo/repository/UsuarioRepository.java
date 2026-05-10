package com.cripto005.demo.repository;

import com.cripto005.demo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Buscar por login
    Usuario findByLogiUsua(String logiUsua);

}