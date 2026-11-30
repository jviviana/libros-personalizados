package com.proyecto.libros.dto;

import com.proyecto.libros.entity.SeccionPlantilla;

public record SeccionResponse(Long id, int orden, String titulo, String guia) {

    public static SeccionResponse de(SeccionPlantilla s) {
        return new SeccionResponse(s.getId(), s.getOrden(), s.getTitulo(), s.getGuia());
    }
}
