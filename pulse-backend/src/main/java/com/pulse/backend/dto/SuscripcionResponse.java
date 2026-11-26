package com.pulse.backend.dto;

public record SuscripcionResponse(
        boolean isPremium,
        String planNombre,
        String mensaje
) {}