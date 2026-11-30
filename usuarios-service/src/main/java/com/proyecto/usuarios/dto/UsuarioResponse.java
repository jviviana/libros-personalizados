package com.proyecto.usuarios.dto;

import com.proyecto.usuarios.entity.Usuario;

// Lo que la API devuelve de un usuario. No incluye el hash de la contraseña.
public record UsuarioResponse(Long id, String nombre, String email, String rol) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol().name());
    }
}
