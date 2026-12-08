package pe.backus.retornos.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pe.backus.retornos.service.AutenticacionService;

/** Controlador MVC de CU01: inicio y cierre de sesión. */
@Controller
public class AccesoController {
    private final AutenticacionService auth;
    public AccesoController(AutenticacionService auth) { this.auth = auth; }

    @GetMapping("/login")
    public String formulario() { return "login"; }

    @PostMapping("/login")
    public String ingresar(@RequestParam String login, @RequestParam String password, HttpSession sesion, Model model) {
        return auth.autenticar(login, password).map(u -> {
            sesion.setAttribute("usuario", u);
            sesion.setAttribute("idCentro", u.getIdCentro());
            return "redirect:/";
        }).orElseGet(() -> {
            model.addAttribute("error", "Usuario o contraseña incorrectos, o usuario inactivo.");
            return "login";
        });
    }

    @PostMapping("/logout")
    public String salir(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }
}
