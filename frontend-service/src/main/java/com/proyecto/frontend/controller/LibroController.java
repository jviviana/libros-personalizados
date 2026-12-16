package com.proyecto.frontend.controller;

import com.proyecto.frontend.client.ApiClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// "Mis libros": listado, formulario, lectura, reintentar y eliminar.
@Controller
@RequestMapping("/libros")
public class LibroController {

    private final ApiClient api;

    public LibroController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("libros", api.get("/api/libros"));
        return "libros/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("plantillas", api.get("/api/plantillas"));
        model.addAttribute("estilos", api.get("/api/estilos"));
        return "libros/formulario";
    }

    @PostMapping("/nuevo")
    public String crear(@RequestParam Map<String, String> datos) {
        Map<?, ?> libro = (Map<?, ?>) api.post("/api/libros", datos);
        return "redirect:/libros/" + libro.get("id");
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("libro", api.get("/api/libros/{id}", id));
        return "libros/detalle";
    }

    @PostMapping("/{id}/reintentar")
    public String reintentar(@PathVariable Long id) {
        api.post("/api/libros/{id}/reintentar", Map.of(), id);
        return "redirect:/libros/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        api.delete("/api/libros/{id}", id);
        return "redirect:/libros";
    }
}
