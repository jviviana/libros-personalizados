package com.proyecto.libros.controller;

import com.proyecto.libros.dto.SeccionRequest;
import com.proyecto.libros.dto.SeccionResponse;
import com.proyecto.libros.service.Permisos;
import com.proyecto.libros.service.PlantillaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Editar y eliminar una sección por su id (solo ADMIN).
// Listar y agregar están en PlantillaController: /api/plantillas/{id}/secciones
@RestController
@RequestMapping("/api/secciones")
public class SeccionController {

    private final PlantillaService service;

    public SeccionController(PlantillaService service) {
        this.service = service;
    }

    @PutMapping("/{id}")
    public SeccionResponse actualizar(@PathVariable Long id,
                                      @RequestHeader("X-User-Role") String rol,
                                      @Valid @RequestBody SeccionRequest req) {
        Permisos.exigirAdmin(rol);
        return service.actualizarSeccion(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @RequestHeader("X-User-Role") String rol) {
        Permisos.exigirAdmin(rol);
        service.eliminarSeccion(id);
    }
}
