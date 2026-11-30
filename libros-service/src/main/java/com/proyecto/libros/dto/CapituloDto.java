package com.proyecto.libros.dto;

import com.proyecto.libros.entity.Capitulo;

public record CapituloDto(int numero, String titulo, String contenido) {

    public static CapituloDto de(Capitulo c) {
        return new CapituloDto(c.getNumero(), c.getTitulo(), c.getContenido());
    }
}
