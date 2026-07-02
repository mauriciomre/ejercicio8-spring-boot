package com.unidad5.ejercicio8.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.unidad5.ejercicio8.exception.NotFoundException;
import com.unidad5.ejercicio8.model.Usuario;
import com.unidad5.ejercicio8.store.UsuarioStore;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioStore usuarioStore;

    public CustomUserDetailsService(UsuarioStore usuarioStore) {
        this.usuarioStore = usuarioStore;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario;
        try {
            usuario = usuarioStore.buscarPorUsername(username);
        } catch (NotFoundException ex) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + username, ex);
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority(usuario.getRol().name())))
                .build();
    }
}
