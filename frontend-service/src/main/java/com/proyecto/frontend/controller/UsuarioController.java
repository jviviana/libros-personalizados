package com.proyecto.frontend.controller;

import com.proyecto.frontend.client.ApiClient;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

// Cuenta: registro, inicio de sesión y datos del usuario.
@Controller
public class UsuarioController {

    private final ApiClient api;

    public UsuarioController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/libros";
    }

    @GetMapping("/login")
    public String verLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam Map<String, String> datos, HttpSession sesion) {
        return iniciarSesion(api.post("/api/auth/login", datos), sesion);
    }

    @GetMapping("/registro")
    public String verRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam Map<String, String> datos, HttpSession sesion) {
        return iniciarSesion(api.post("/api/auth/register", datos), sesion);
    }

    @PostMapping("/logout")
    public String salir(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/cuenta")
    public String verCuenta(HttpSession sesion) {
        return sesion.getAttribute("usuario") == null ? "redirect:/login" : "cuenta";
    }

    @PostMapping("/cuenta")
    public String actualizar(@RequestParam Map<String, String> datos, HttpSession sesion) {
        if (datos.get("password").isBlank()) {
            datos.remove("password");     // vacía = conservar la contraseña actual
        }
        Map<?, ?> usuario = (Map<?, ?>) sesion.getAttribute("usuario");
        sesion.setAttribute("usuario", api.put("/api/usuarios/{id}", datos, usuario.get("id")));
        return "redirect:/cuenta";
    }

    // El token y los datos del usuario quedan guardados en la sesión.
    private String iniciarSesion(Object respuesta, HttpSession sesion) {
        Map<?, ?> auth = (Map<?, ?>) respuesta;
        sesion.setAttribute("token", auth.get("token"));
        sesion.setAttribute("usuario", auth.get("usuario"));
        return "redirect:/libros";
    }
}
