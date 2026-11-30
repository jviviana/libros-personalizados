package com.proyecto.libros.dto;

import com.proyecto.libros.entity.EstiloIlustracion;

public record EstiloResponse(Long id, String nombre, String descripcion) {

    public static EstiloResponse de(EstiloIlustracion e) {
        return new EstiloResponse(e.getId(), e.getNombre(), e.getDescripcion());
    }
}
