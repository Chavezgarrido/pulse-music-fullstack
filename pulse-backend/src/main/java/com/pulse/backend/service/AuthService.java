package com.pulse.backend.service;

import com.pulse.backend.dto.AuthResponse;
import com.pulse.backend.dto.LoginRequest;
import com.pulse.backend.dto.RegisterRequest;
import com.pulse.backend.model.Plan;
import com.pulse.backend.model.Suscripcion;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.repository.PlanRepository;
import com.pulse.backend.repository.SuscripcionRepository;
import com.pulse.backend.repository.UsuarioRepository;
import com.pulse.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PlanRepository planRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new IllegalArgumentException("Este correo electrónico ya está registrado.");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.name().trim())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();

        usuario = usuarioRepository.save(usuario);

        Plan planFree = planRepository.findByNombre("Pulse Free")
                .orElseThrow(() -> new IllegalStateException("Plan 'Pulse Free' no encontrado en la BD"));

        Suscripcion suscripcionFree = Suscripcion.builder()
                .usuario(usuario)
                .plan(planFree)
                .estado(Suscripcion.Estado.activa)
                .renovacionAutomatica(false)
                .fechaInicio(LocalDateTime.now())
                .build();

        suscripcionRepository.save(suscripcionFree);

        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, usuario.getNombre(), usuario.getEmail(), false, usuario.getRol().name());
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().trim(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new IllegalArgumentException("Correo electrónico o contraseña incorrectos.");
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new IllegalArgumentException("Correo electrónico o contraseña incorrectos."));

        boolean isPremium = suscripcionRepository.isUsuarioPremium(usuario.getId());
        String token = jwtService.generateToken(usuario);

        return new AuthResponse(token, usuario.getNombre(), usuario.getEmail(), isPremium, usuario.getRol().name());
    }

    /**
     * Renovación del token: el usuario ya autenticado (con un token todavía válido)
     * recibe uno nuevo con la vigencia completa, sin volver a ingresar la contraseña.
     */
    @Transactional(readOnly = true)
    public AuthResponse refresh(Usuario actual) {
        Usuario usuario = usuarioRepository.findById(actual.getId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        boolean isPremium = suscripcionRepository.isUsuarioPremium(usuario.getId());
        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, usuario.getNombre(), usuario.getEmail(), isPremium, usuario.getRol().name());
    }
}