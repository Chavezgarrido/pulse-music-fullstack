package com.pulse.backend.service;

import com.pulse.backend.dto.AuthResponse;
import com.pulse.backend.dto.ProfileResponse;
import com.pulse.backend.dto.UpdateProfileRequest;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.repository.SuscripcionRepository;
import com.pulse.backend.repository.UsuarioRepository;
import com.pulse.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UsuarioServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private SuscripcionRepository suscripcionRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @InjectMocks private UsuarioService usuarioService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L)
                .nombre("Ana")
                .email("ana@correo.cl")
                .passwordHash("hash-viejo")
                .build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("token-nuevo");
    }

    @Test
    void obtenerPerfil_devuelveDatosYEstadoPremium() {
        when(suscripcionRepository.isUsuarioPremium(1L)).thenReturn(true);

        ProfileResponse perfil = usuarioService.obtenerPerfil(usuario);

        assertEquals("Ana", perfil.name());
        assertEquals("ana@correo.cl", perfil.email());
        assertTrue(perfil.isPremium());
    }

    @Test
    void actualizarPerfil_cambiaNombreYEmiteNuevoToken() {
        UpdateProfileRequest request = new UpdateProfileRequest("Ana María", "ana@correo.cl", null);

        AuthResponse respuesta = usuarioService.actualizarPerfil(usuario, request);

        assertEquals("Ana María", respuesta.name());
        assertEquals("token-nuevo", respuesta.token());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void actualizarPerfil_conPassword_laGuardaEncriptada() {
        when(passwordEncoder.encode("nueva123")).thenReturn("hash-nuevo");
        UpdateProfileRequest request = new UpdateProfileRequest("Ana", "ana@correo.cl", "nueva123");

        usuarioService.actualizarPerfil(usuario, request);

        assertEquals("hash-nuevo", usuario.getPasswordHash());
    }

    @Test
    void actualizarPerfil_conCorreoYaRegistrado_lanzaExcepcion() {
        when(usuarioRepository.existsByEmailIgnoreCase("otro@correo.cl")).thenReturn(true);
        UpdateProfileRequest request = new UpdateProfileRequest("Ana", "otro@correo.cl", null);

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(usuario, request));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void eliminarCuenta_borraAlUsuario() {
        usuarioService.eliminarCuenta(usuario);

        verify(usuarioRepository).delete(usuario);
    }
}
