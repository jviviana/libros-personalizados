package com.proyecto.generador.controller;

import com.proyecto.generador.dto.CapituloDto;
import com.proyecto.generador.dto.GeneracionRequest;
import com.proyecto.generador.service.GeneradorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Lo llama libros-service (no el usuario directamente) al crear o reintentar un libro.
@RestController
@RequestMapping("/api/generador")
public class GeneradorController {

    private final GeneradorService service;

    public GeneradorController(GeneradorService service) {
        this.service = service;
    }

    // POST http://localhost:8083/api/generador/capitulos
    @PostMapping("/capitulos")
    public List<CapituloDto> generar(@Valid @RequestBody GeneracionRequest req) {
        return service.generar(req);
    }
}
