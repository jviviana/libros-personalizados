package com.proyecto.generador.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

// Lo que libros-service le pide al generador: los datos del formulario
// y las secciones de la plantilla elegida.
public record GeneracionRequest(
        @NotBlank String protagonista,
        @NotBlank String tema,
        @NotBlank String tono,
        @Min(3) @Max(12) int numCapitulos,
        @NotEmpty List<@Valid SeccionDto> secciones) {
}
