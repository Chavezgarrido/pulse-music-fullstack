package com.pulse.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record SuscripcionRequest(
        @NotBlank(message = "El método de pago es obligatorio")
        String metodo,
        String numeroTarjeta
) {}