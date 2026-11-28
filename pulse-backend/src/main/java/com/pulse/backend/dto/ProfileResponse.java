package com.pulse.backend.dto;

public record ProfileResponse(
        String name,
        String email,
        boolean isPremium
) {}
