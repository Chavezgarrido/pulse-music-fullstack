package com.pulse.backend.service;

import com.pulse.backend.dto.AuthResponse;
import com.pulse.backend.dto.UserSummary;
import com.pulse.backend.model.Rol;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.repository.PlanRepository;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceRefreshTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PlanRepository planRepository;
    @Mock private SuscripcionRepository suscripcionRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @InjectMocks private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder().id(1L).nombre("Ana").email("ana@correo.cl").passwordHash("h").build();
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("token-renovado");
    }

    @Test
    void refresh_entregaTokenNuevoConDatosYRolDelUsuario() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(suscripcionRepository.isUsuarioPremium(1L)).thenReturn(true);

        AuthResponse respuesta = authService.refresh(usuario);

        assertEquals("token-renovado", respuesta.token());
        assertEquals("ana@correo.cl", respuesta.email());
        assertTrue(respuesta.isPremium());
        assertEquals("USER", respuesta.role());
    }

    @Test
    void refresh_deAdministradorIndicaRolAdmin() {
        usuario.setRol(Rol.ADMIN);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertEquals("ADMIN", authService.refresh(usuario).role());
    }

    @Test
    void refresh_conUsuarioInexistenteLanzaError() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> authService.refresh(usuario));
    }

    @Test
    void listarUsuarios_devuelveResumenConRol() {
        Usuario admin = Usuario.builder().id(2L).nombre("Admin").email("admin@pulse.cl").passwordHash("h").rol(Rol.ADMIN).build();
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario, admin));
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, suscripcionRepository, passwordEncoder, jwtService);

        List<UserSummary> lista = usuarioService.listarUsuarios();

        assertEquals(2, lista.size());
        assertEquals("USER", lista.get(0).role());
        assertEquals("ADMIN", lista.get(1).role());
    }
}
