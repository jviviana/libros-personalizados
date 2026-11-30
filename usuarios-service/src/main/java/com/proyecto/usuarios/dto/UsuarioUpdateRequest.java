package com.proyecto.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que llegan en PUT /api/usuarios/{id}.
// password es opcional: si viene vacío, se conserva la contraseña actual.
public record UsuarioUpdateRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(min = 6, max = 72) String password) {
}
