package com.proyecto.usuarios.controller;

import com.proyecto.usuarios.dto.UsuarioResponse;
import com.proyecto.usuarios.dto.UsuarioUpdateRequest;
import com.proyecto.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// CRUD de usuarios. Las cabeceras X-User-Id y X-User-Role las agrega el gateway
// a partir del JWT; el servicio las usa para decidir quién puede hacer qué.
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // GET /api/usuarios -> solo ADMIN
    @GetMapping
    public List<UsuarioResponse> listar(@RequestHeader("X-User-Role") String rol) {
        return service.listar(rol);
    }

    // GET /api/usuarios/{id} -> ADMIN o el propio usuario
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id,
                                   @RequestHeader("X-User-Id") Long usuarioId,
                                   @RequestHeader("X-User-Role") String rol) {
        return service.obtener(id, usuarioId, rol);
    }

    // PUT /api/usuarios/{id} -> solo el propio usuario
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @RequestHeader("X-User-Id") Long usuarioId,
                                      @Valid @RequestBody UsuarioUpdateRequest req) {
        return service.actualizar(id, usuarioId, req);
    }

    // DELETE /api/usuarios/{id} -> solo ADMIN
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @RequestHeader("X-User-Role") String rol) {
        service.eliminar(id, rol);
    }
}
