package com.usalesiana.proyecto_integrador.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.usalesiana.proyecto_integrador.model.Usuario;
import com.usalesiana.proyecto_integrador.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listarUsuarios(HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        model.addAttribute("usuarios", usuarioService.obtenerTodos());
        model.addAttribute("usuarioLogueado", usuarioLogueado);
        return "usuarios";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        model.addAttribute("usuario", new Usuario());
        model.addAttribute("usuarioLogueado", usuarioLogueado);
        return "usuario-form";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        Usuario usuario = usuarioService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        model.addAttribute("usuario", usuario);
        model.addAttribute("usuarioLogueado", usuarioLogueado);
        return "usuario-form";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute("usuarioForm") Usuario usuarioForm,
            Model model,
            HttpSession session) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        try {
            if (usuarioForm.getId() == null) {
                if (usuarioService.correoExiste(usuarioForm.getCorreo())) {
                    model.addAttribute("error", "El correo ya está registrado");
                    model.addAttribute("usuario", usuarioForm);
                    model.addAttribute("usuarioLogueado", usuarioLogueado);
                    return "usuario-form";
                }
                if (usuarioService.usuarioExiste(usuarioForm.getUsuario())) {
                    model.addAttribute("error", "El nombre de usuario ya está registrado");
                    model.addAttribute("usuario", usuarioForm);
                    model.addAttribute("usuarioLogueado", usuarioLogueado);
                    return "usuario-form";
                }
                if (usuarioForm.getSaldo() == null) {
                    usuarioForm.setSaldo(BigDecimal.ZERO);
                }
            } else {
                Usuario usuarioExistente = usuarioService.obtenerPorId(usuarioForm.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
                usuarioForm.setSaldo(usuarioExistente.getSaldo());
            }

            usuarioService.guardar(usuarioForm);
            return "redirect:/usuarios";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuario", usuarioForm);
            model.addAttribute("usuarioLogueado", usuarioLogueado);
            return "usuario-form";
        }
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return "redirect:/usuarios";
    }
}
