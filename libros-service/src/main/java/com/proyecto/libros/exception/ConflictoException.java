package com.proyecto.libros.exception;

// Nombre repetido o recurso en uso (por ejemplo, borrar una plantilla con libros) -> 409.
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
