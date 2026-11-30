package com.proyecto.libros.controller;

import com.proyecto.libros.dto.LibroRequest;
import com.proyecto.libros.dto.LibroResponse;
import com.proyecto.libros.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// X-User-Id lo agrega el gateway a partir del JWT: cada usuario solo ve y modifica sus libros.
@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService service;

    public LibroController(LibroService service) {
        this.service = service;
    }

    @GetMapping
    public List<LibroResponse> listar(@RequestHeader("X-User-Id") Long usuarioId) {
        return service.listarPorUsuario(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LibroResponse crear(@RequestHeader("X-User-Id") Long usuarioId,
                               @Valid @RequestBody LibroRequest req) {
        return service.crear(usuarioId, req);
    }

    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id,
                                 @RequestHeader("X-User-Id") Long usuarioId) {
        return service.obtener(id, usuarioId);
    }

    @PutMapping("/{id}")
    public LibroResponse actualizar(@PathVariable Long id,
                                    @RequestHeader("X-User-Id") Long usuarioId,
                                    @Valid @RequestBody LibroRequest req) {
        return service.actualizar(id, usuarioId, req);
    }

    // Vuelve a pedir los capítulos cuando la generación falló (estado ERROR_GENERACION).
    @PostMapping("/{id}/reintentar")
    public LibroResponse reintentar(@PathVariable Long id,
                                    @RequestHeader("X-User-Id") Long usuarioId) {
        return service.reintentar(id, usuarioId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id,
                         @RequestHeader("X-User-Id") Long usuarioId) {
        service.eliminar(id, usuarioId);
    }
}
