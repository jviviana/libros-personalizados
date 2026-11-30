package com.proyecto.usuarios.exception;

// Se lanza cuando un id no existe -> 404.
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con id " + id + " no existe");
    }
}
