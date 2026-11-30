package com.proyecto.usuarios.dto;

// Respuesta de login y registro: el token JWT más los datos básicos del usuario.
// El front-end guarda token y rol en la sesión HTTP.
public record AuthResponse(String token, UsuarioResponse usuario) {
}
