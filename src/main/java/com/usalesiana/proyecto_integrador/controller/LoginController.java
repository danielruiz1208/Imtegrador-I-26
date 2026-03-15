package com.usalesiana.proyecto_integrador.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.usalesiana.proyecto_integrador.model.Usuario;
import com.usalesiana.proyecto_integrador.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private final UsuarioService usuarioService;

    public LoginController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String mostrarLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String usuario,
            @RequestParam String contrasena,
            HttpSession session,
            Model model) {
        Optional<Usuario> usuarioEncontrado = usuarioService.autenticar(usuario, contrasena);

        if (usuarioEncontrado.isPresent()) {
            session.setAttribute("usuarioLogueado", usuarioEncontrado.get());
            return "redirect:/usuarios";
        } else {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
