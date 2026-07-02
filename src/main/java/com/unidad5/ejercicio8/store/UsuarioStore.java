package com.unidad5.ejercicio8.store;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.unidad5.ejercicio8.exception.NotFoundException;
import com.unidad5.ejercicio8.model.Usuario;

@Component
public class UsuarioStore {

    private final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();

    public boolean existePorUsername(String username) {
        return usuarios.containsKey(username);
    }

    public Usuario guardar(Usuario usuario) {
        usuarios.put(usuario.getUsername(), usuario);
        return usuario;
    }

    public Usuario buscarPorUsername(String username) {
        Usuario usuario = usuarios.get(username);
        if (usuario == null) {
            throw new NotFoundException("Usuario no encontrado: " + username);
        }
        return usuario;
    }
}
