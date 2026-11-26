package com.pulse.backend.controller;

import com.pulse.backend.dto.TrackDTO;
import com.pulse.backend.model.Usuario;
import com.pulse.backend.service.MeGustaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class MeGustaController {

    private final MeGustaService meGustaService;

    @GetMapping
    public ResponseEntity<List<TrackDTO>> getFavorites(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(meGustaService.obtenerMisMeGusta(usuario));
    }

    @PostMapping("/toggle")
    public ResponseEntity<List<TrackDTO>> toggleFavorite(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody TrackDTO trackDto
    ) {
        return ResponseEntity.ok(meGustaService.toggleLike(usuario, trackDto));
    }
}