package com.pulse.backend.dto;

public record UserSummary(
        Long id,
        String name,
        String email,
        String role
) {}
