package com.proyecto.usuarios.exception;

// Se lanza cuando el correo ya está registrado -> 409.
public class CorreoDuplicadoException extends RuntimeException {
    public CorreoDuplicadoException(String email) {
        super("El correo " + email + " ya está registrado");
    }
}
