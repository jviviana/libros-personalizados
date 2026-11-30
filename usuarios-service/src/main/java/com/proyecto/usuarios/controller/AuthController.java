package com.proyecto.usuarios.controller;

import com.proyecto.usuarios.dto.AuthResponse;
import com.proyecto.usuarios.dto.LoginRequest;
import com.proyecto.usuarios.dto.RegistroRequest;
import com.proyecto.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Endpoints públicos: el gateway NO pide JWT en /api/auth/**.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    // POST http://localhost:8081/api/auth/register
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return service.registrar(req);
    }

    // POST http://localhost:8081/api/auth/login
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
