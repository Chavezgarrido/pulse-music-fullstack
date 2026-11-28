package com.pulse.backend.controller;

import com.pulse.backend.dto.AuthResponse;
import com.pulse.backend.dto.ProfileResponse;
import com.pulse.backend.dto.UpdateProfileRequest;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> obtenerPerfil(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(usuarioService.obtenerPerfil(usuario));
    }

    @PutMapping("/me")
    public ResponseEntity<AuthResponse> actualizarPerfil(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(usuario, request));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> eliminarCuenta(@AuthenticationPrincipal Usuario usuario) {
        usuarioService.eliminarCuenta(usuario);
        return ResponseEntity.noContent().build();
    }
}
