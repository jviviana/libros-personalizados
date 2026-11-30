package com.proyecto.frontend.controller;

import com.proyecto.frontend.client.ApiClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Administración de estilos de ilustración (la API solo deja cambiarlos al ADMIN).
@Controller
@RequestMapping("/admin/estilos")
public class EstiloController {

    private final ApiClient api;

    public EstiloController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("estilos", api.get("/api/estilos"));
        return "admin/estilos";
    }

    @PostMapping
    public String crear(@RequestParam Map<String, String> datos) {
        api.post("/api/estilos", datos);
        return "redirect:/admin/estilos";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @RequestParam Map<String, String> datos) {
        api.put("/api/estilos/{id}", datos, id);
        return "redirect:/admin/estilos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        api.delete("/api/estilos/{id}", id);
        return "redirect:/admin/estilos";
    }
}
