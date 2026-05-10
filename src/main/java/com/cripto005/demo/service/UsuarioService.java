package com.cripto005.demo.service;


import java.util.List;

import com.cripto005.demo.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cripto005.demo.repository.UsuarioRepository;


@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    public List<Usuario> listar() {
        return repository.findAll();
    }

    public Usuario guardar(Usuario usuario) {
        return repository.save(usuario);
    }

    public Usuario obtenerPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }

    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    public Usuario login(String usuario, String password) {
        Usuario u = repository.findByLogiUsua(usuario);
        if (u != null && u.getPassUsua().equals(password)) {
            return u;
        }
        return null;
    }
}