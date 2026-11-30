package com.proyecto.libros.entity;

public enum EstadoLibro {
    PENDIENTE,          // recién creado, aún sin capítulos
    GENERADO,           // el generador devolvió los capítulos
    ERROR_GENERACION    // el generador falló (Circuit Breaker); se puede reintentar
}
