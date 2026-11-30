package com.proyecto.libros.exception;

// Los datos tienen el formato correcto pero no cumplen una regla del negocio -> 400.
// Ejemplo: pedir 8 capítulos con una plantilla que solo tiene 6 secciones.
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
