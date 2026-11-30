package com.proyecto.usuarios.exception;

import java.time.LocalDateTime;
import java.util.Map;

// JSON de error uniforme que devuelven todos los endpoints.
// "campos" solo trae datos cuando falla una validación (@Valid).
public record ErrorResponse(LocalDateTime fecha, int status, String error, String mensaje,
                            Map<String, String> campos) {

    public static ErrorResponse de(int status, String error, String mensaje) {
        return new ErrorResponse(LocalDateTime.now(), status, error, mensaje, Map.of());
    }
}
