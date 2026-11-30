package com.proyecto.libros.dto;

import java.util.List;

// Lo que libros-service le manda a generador-service para armar los capítulos.
// Tiene los mismos campos que GeneracionRequest del generador.
public record GeneracionRequest(String protagonista, String tema, String tono,
                                int numCapitulos, List<SeccionGeneracionDto> secciones) {
}
