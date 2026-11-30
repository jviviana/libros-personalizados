package com.proyecto.libros.dto;

import jakarta.validation.constraints.*;

// Las 9 características del formulario /libros/nuevo (Anexo A).
public record LibroRequest(
        @NotNull Long plantillaId,
        @NotNull Long estiloId,
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 80) String protagonista,
        @Min(1) @Max(99) int edadLector,
        @NotBlank @Size(max = 300) String tema,
        @NotBlank @Pattern(regexp = "divertido|emotivo|aventurero|educativo",
                message = "debe ser divertido, emotivo, aventurero o educativo") String tono,
        @Min(3) @Max(12) int numCapitulos,
        @Size(max = 300) String dedicatoria) {
}
