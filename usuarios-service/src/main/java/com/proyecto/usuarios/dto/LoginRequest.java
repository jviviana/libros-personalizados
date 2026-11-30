package com.proyecto.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Datos que llegan en POST /api/auth/login.
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
}
