package com.pulse.backend.controller;

import com.pulse.backend.dto.SuscripcionRequest;
import com.pulse.backend.dto.SuscripcionResponse;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.service.SuscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SuscripcionController {

    private final SuscripcionService suscripcionService;

    @PostMapping("/upgrade")
    public ResponseEntity<SuscripcionResponse> upgrade(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody SuscripcionRequest request
    ) {
        return ResponseEntity.ok(suscripcionService.suscribirPremium(usuario, request));
    }

    @PostMapping("/cancel")
    public ResponseEntity<SuscripcionResponse> cancel(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(suscripcionService.cancelarPremium(usuario));
    }
}