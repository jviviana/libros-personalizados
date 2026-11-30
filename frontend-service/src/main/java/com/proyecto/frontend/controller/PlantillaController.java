package com.proyecto.frontend.controller;

import com.proyecto.frontend.client.ApiClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Administración de plantillas y sus secciones (la API solo deja cambiarlas al ADMIN).
@Controller
@RequestMapping("/admin/plantillas")
public class PlantillaController {

    private final ApiClient api;

    public PlantillaController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("plantillas", api.get("/api/plantillas"));
        return "admin/plantillas";
    }

    @PostMapping
    public String crear(@RequestParam Map<String, String> datos) {
        Map<?, ?> plantilla = (Map<?, ?>) api.post("/api/plantillas", datos);
        return "redirect:/admin/plantillas/" + plantilla.get("id");
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("plantilla", api.get("/api/plantillas/{id}", id));
        return "admin/plantilla";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @RequestParam Map<String, String> datos) {
        api.put("/api/plantillas/{id}", datos, id);
        return "redirect:/admin/plantillas/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        api.delete("/api/plantillas/{id}", id);
        return "redirect:/admin/plantillas";
    }

    @PostMapping("/{id}/secciones")
    public String agregarSeccion(@PathVariable Long id, @RequestParam Map<String, String> datos) {
        api.post("/api/plantillas/{id}/secciones", datos, id);
        return "redirect:/admin/plantillas/" + id;
    }

    @PostMapping("/{id}/secciones/{seccionId}")
    public String actualizarSeccion(@PathVariable Long id, @PathVariable Long seccionId,
                                    @RequestParam Map<String, String> datos) {
        api.put("/api/secciones/{id}", datos, seccionId);
        return "redirect:/admin/plantillas/" + id;
    }

    @PostMapping("/{id}/secciones/{seccionId}/eliminar")
    public String eliminarSeccion(@PathVariable Long id, @PathVariable Long seccionId) {
        api.delete("/api/secciones/{id}", seccionId);
        return "redirect:/admin/plantillas/" + id;
    }
}
