package com.proyecto.libros.controller;

import com.proyecto.libros.dto.PlantillaRequest;
import com.proyecto.libros.dto.PlantillaResponse;
import com.proyecto.libros.dto.SeccionRequest;
import com.proyecto.libros.dto.SeccionResponse;
import com.proyecto.libros.service.Permisos;
import com.proyecto.libros.service.PlantillaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Consultar: cualquier usuario autenticado. Crear, editar y eliminar: solo ADMIN.
@RestController
@RequestMapping("/api/plantillas")
public class PlantillaController {

    private final PlantillaService service;

    public PlantillaController(PlantillaService service) {
        this.service = service;
    }

    @GetMapping
    public List<PlantillaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PlantillaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlantillaResponse crear(@RequestHeader("X-User-Role") String rol,
                                   @Valid @RequestBody PlantillaRequest req) {
        Permisos.exigirAdmin(rol);
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public PlantillaResponse actualizar(@PathVariable Long id,
                                        @RequestHeader("X-User-Role") String rol,
                                        @Valid @RequestBody PlantillaRequest req) {
        Permisos.exigirAdmin(rol);
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @RequestHeader("X-User-Role") String rol) {
        Permisos.exigirAdmin(rol);
        service.eliminar(id);
    }

    // ---------- Secciones de una plantilla ----------

    @GetMapping("/{id}/secciones")
    public List<SeccionResponse> listarSecciones(@PathVariable Long id) {
        return service.listarSecciones(id);
    }

    @PostMapping("/{id}/secciones")
    @ResponseStatus(HttpStatus.CREATED)
    public SeccionResponse agregarSeccion(@PathVariable Long id,
                                          @RequestHeader("X-User-Role") String rol,
                                          @Valid @RequestBody SeccionRequest req) {
        Permisos.exigirAdmin(rol);
        return service.agregarSeccion(id, req);
    }
}
