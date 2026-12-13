package com.pulse.backend.model;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioRolTest {

    @Test
    void usuarioNuevoTieneRolUserPorDefecto() {
        Usuario usuario = Usuario.builder().id(1L).nombre("Ana").email("ana@correo.cl").passwordHash("h").build();

        assertEquals(Rol.USER, usuario.getRol());
        assertTrue(usuario.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList().contains("ROLE_USER"));
    }

    @Test
    void administradorExponeRoleAdmin() {
        Usuario admin = Usuario.builder().id(2L).nombre("Admin").email("admin@pulse.cl").passwordHash("h").rol(Rol.ADMIN).build();

        assertEquals(1, admin.getAuthorities().size());
        assertEquals("ROLE_ADMIN", admin.getAuthorities().iterator().next().getAuthority());
    }
}
