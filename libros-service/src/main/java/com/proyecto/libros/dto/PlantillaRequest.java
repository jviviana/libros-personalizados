package com.proyecto.libros.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlantillaRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 50) String genero,
        @Size(max = 300) String descripcion) {
}
