package com.proyecto.libros.controller;

import com.proyecto.libros.dto.EstiloRequest;
import com.proyecto.libros.dto.EstiloResponse;
import com.proyecto.libros.service.EstiloService;
import com.proyecto.libros.service.Permisos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Consultar: cualquier usuario autenticado. Crear, editar y eliminar: solo ADMIN.
@RestController
@RequestMapping("/api/estilos")
public class EstiloController {

    private final EstiloService service;

    public EstiloController(EstiloService service) {
        this.service = service;
    }

    @GetMapping
    public List<EstiloResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public EstiloResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstiloResponse crear(@RequestHeader("X-User-Role") String rol,
                                @Valid @RequestBody EstiloRequest req) {
        Permisos.exigirAdmin(rol);
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public EstiloResponse actualizar(@PathVariable Long id,
                                     @RequestHeader("X-User-Role") String rol,
                                     @Valid @RequestBody EstiloRequest req) {
        Permisos.exigirAdmin(rol);
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @RequestHeader("X-User-Role") String rol) {
        Permisos.exigirAdmin(rol);
        service.eliminar(id);
    }
}
