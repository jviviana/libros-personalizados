package com.proyecto.libros.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// La guía puede usar los marcadores {protagonista}, {tema} y {tono}.
public record SeccionRequest(
        @Min(1) int orden,
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 500) String guia) {
}
