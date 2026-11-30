package com.proyecto.libros.service;

import com.proyecto.libros.exception.AccesoDenegadoException;

// El gateway agrega X-User-Role a partir del JWT. Aquí se revisa que sea ADMIN
// para las operaciones que cambian el catálogo (plantillas, secciones y estilos).
public final class Permisos {

    private Permisos() {
    }

    public static void exigirAdmin(String rol) {
        if (!"ADMIN".equals(rol)) {
            throw new AccesoDenegadoException("Solo un administrador puede modificar el catálogo");
        }
    }
}
