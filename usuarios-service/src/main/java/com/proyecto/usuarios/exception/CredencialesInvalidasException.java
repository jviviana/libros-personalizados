package com.proyecto.usuarios.exception;

// Correo o contraseña incorrectos en el login -> 401.
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}
