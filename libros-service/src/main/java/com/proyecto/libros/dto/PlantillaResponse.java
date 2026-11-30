package com.proyecto.libros.dto;

import com.proyecto.libros.entity.Plantilla;

import java.util.List;

public record PlantillaResponse(Long id, String nombre, String genero, String descripcion,
                                List<SeccionResponse> secciones) {

    public static PlantillaResponse de(Plantilla p) {
        return new PlantillaResponse(p.getId(), p.getNombre(), p.getGenero(), p.getDescripcion(),
                p.getSecciones().stream().map(SeccionResponse::de).toList());
    }
}
