package com.unidad5.ejercicio8.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.unidad5.ejercicio8.dto.AuthResponseDTO;
import com.unidad5.ejercicio8.dto.LoginRequestDTO;
import com.unidad5.ejercicio8.dto.RegisterRequestDTO;
import com.unidad5.ejercicio8.dto.UsuarioResponseDTO;
import com.unidad5.ejercicio8.exception.ConflictException;
import com.unidad5.ejercicio8.model.Rol;
import com.unidad5.ejercicio8.model.Usuario;
import com.unidad5.ejercicio8.security.CustomUserDetailsService;
import com.unidad5.ejercicio8.security.JwtService;
import com.unidad5.ejercicio8.store.UsuarioStore;

@Service
public class AuthService {

    private final UsuarioStore usuarioStore;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(
            UsuarioStore usuarioStore,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService) {
        this.usuarioStore = usuarioStore;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public UsuarioResponseDTO register(RegisterRequestDTO request) {
        if (usuarioStore.existePorUsername(request.getUsername())) {
            throw new ConflictException("El username ya esta en uso: " + request.getUsername());
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.getUsername());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(Rol.ROLE_LECTOR);
        usuarioStore.guardar(usuario);

        return new UsuarioResponseDTO(usuario.getUsername(), usuario.getRol().name());
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtService.generateToken(userDetails);
        String rol = userDetails.getAuthorities().iterator().next().getAuthority();

        return new AuthResponseDTO(token, "Bearer", userDetails.getUsername(), rol, jwtService.getExpirationMs());
    }
}
