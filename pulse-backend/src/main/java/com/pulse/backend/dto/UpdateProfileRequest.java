package com.pulse.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Formato de correo inválido")
        String email,

        // Opcional: si se omite, la contraseña actual no cambia.
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password
) {}
