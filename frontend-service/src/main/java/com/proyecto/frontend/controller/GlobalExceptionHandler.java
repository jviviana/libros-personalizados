package com.proyecto.frontend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Map;

// Muestra en pantalla los errores que responde la API.
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpClientErrorException.class)
    public String errorDeLaApi(HttpClientErrorException ex, Model model) {
        // 401: sin sesión, token vencido o correo/contraseña incorrectos
        if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            return "redirect:/login?error";
        }
        model.addAttribute("respuesta", ex.getResponseBodyAs(Map.class));
        return "error";
    }
}
