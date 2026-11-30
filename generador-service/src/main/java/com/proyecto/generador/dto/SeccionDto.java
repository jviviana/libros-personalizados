package com.proyecto.generador.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// Una sección de la plantilla, tal como la manda libros-service.
// La guía lleva los marcadores {protagonista}, {tema} y {tono}.
public record SeccionDto(
        @Min(1) int orden,
        @NotBlank String titulo,
        @NotBlank String guia) {
}
