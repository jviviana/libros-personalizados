package com.proyecto.usuarios.exception;

// El usuario está autenticado pero no tiene permiso sobre el recurso -> 403.
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
