package com.pulse.backend.service;

import com.pulse.backend.dto.AuthResponse;
import com.pulse.backend.dto.ProfileResponse;
import com.pulse.backend.dto.UpdateProfileRequest;
import com.pulse.backend.dto.UserSummary;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.repository.SuscripcionRepository;
import com.pulse.backend.repository.UsuarioRepository;
import com.pulse.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public ProfileResponse obtenerPerfil(Usuario actual) {
        Usuario usuario = buscar(actual);
        boolean isPremium = suscripcionRepository.isUsuarioPremium(usuario.getId());
        return new ProfileResponse(usuario.getNombre(), usuario.getEmail(), isPremium);
    }

    @Transactional
    public AuthResponse actualizarPerfil(Usuario actual, UpdateProfileRequest request) {
        Usuario usuario = buscar(actual);

        String nuevoEmail = request.email().trim().toLowerCase();
        if (!nuevoEmail.equalsIgnoreCase(usuario.getEmail())
                && usuarioRepository.existsByEmailIgnoreCase(nuevoEmail)) {
            throw new IllegalArgumentException("Este correo electrónico ya está registrado.");
        }

        usuario.setNombre(request.name().trim());
        usuario.setEmail(nuevoEmail);
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        usuario = usuarioRepository.save(usuario);

        boolean isPremium = suscripcionRepository.isUsuarioPremium(usuario.getId());
        // El token lleva el correo como identidad: se emite uno nuevo por si el correo cambió.
        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, usuario.getNombre(), usuario.getEmail(), isPremium, usuario.getRol().name());
    }

    @Transactional
    public void eliminarCuenta(Usuario actual) {
        // Las suscripciones, pagos y "me gusta" se eliminan por ON DELETE CASCADE en la base de datos.
        usuarioRepository.delete(buscar(actual));
    }

    /** Solo para administradores: lista todas las cuentas registradas. */
    @Transactional(readOnly = true)
    public List<UserSummary> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> new UserSummary(u.getId(), u.getNombre(), u.getEmail(), u.getRol().name()))
                .toList();
    }

    private Usuario buscar(Usuario actual) {
        return usuarioRepository.findById(actual.getId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
    }
}
