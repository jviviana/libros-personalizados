package com.proyecto.libros.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EstiloRequest(
        @NotBlank @Size(max = 80) String nombre,
        @Size(max = 300) String descripcion) {
}
