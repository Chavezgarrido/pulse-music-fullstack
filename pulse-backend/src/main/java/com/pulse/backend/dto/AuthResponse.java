package com.pulse.backend.dto;

public record AuthResponse(
        String token,
        String name,
        String email,
        boolean isPremium,
        String role
) {}
