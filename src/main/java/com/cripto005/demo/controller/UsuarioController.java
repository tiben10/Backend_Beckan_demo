package com.cripto005.demo.controller;

import java.util.List;

import com.cripto005.demo.dto.response.LoginResponse;
import com.cripto005.demo.model.Usuario;
import com.cripto005.demo.security.JwtUtil;
import com.cripto005.demo.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.cripto005.demo.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    // Listar
    @GetMapping
    public List<Usuario> listar() {
        return service.listar();
    }

    // Obtener por ID
    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Integer id) {
        return service.obtenerPorId(id);
    }

    // Guardar
    @PostMapping
    public Usuario guardar(@RequestBody Usuario usuario) {
        return service.guardar(usuario);
    }

    // Actualizar
    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Integer id, @RequestBody Usuario usuario) {
        usuario.setCodiUsua(id);
        return service.guardar(usuario);
    }

    // Eliminar
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    // Login
    @PostMapping("/login")
    public LoginResponse login(@RequestBody Usuario usuario) {
        String passwordHash = HashUtil.sha256ConSalt(usuario.getPassUsua());

        Usuario resultado = service.login(usuario.getLogiUsua(), passwordHash);
        if (resultado != null) {
            JwtUtil jwtUtil = new JwtUtil();
            String response = jwtUtil.generarToken(resultado.getLogiUsua());
            return new LoginResponse("OK", response);
        }
        return new LoginResponse("Error", "Credenciales no validos");
    }
}
