package com.usalesiana.proyecto_integrador.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.usalesiana.proyecto_integrador.model.TipoUsuario;
import com.usalesiana.proyecto_integrador.model.Usuario;
import com.usalesiana.proyecto_integrador.service.MovimientoService;
import com.usalesiana.proyecto_integrador.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;
    private final UsuarioService usuarioService;

    public MovimientoController(MovimientoService movimientoService, UsuarioService usuarioService) {
        this.movimientoService = movimientoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String mostrarMovimientos(HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        if (usuarioLogueado.getTipoUsuario() == TipoUsuario.administrador) {
            model.addAttribute("usuarios", usuarioService.obtenerTodos());
        } else {
            model.addAttribute("usuarios", java.util.Collections.singletonList(usuarioLogueado));
        }

        model.addAttribute("usuarioLogueado", usuarioLogueado);
        return "movimientos";
    }

    @GetMapping("/usuario/{id}")
    public String verMovimientosUsuario(@PathVariable Long id, HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        if (usuarioLogueado.getTipoUsuario() == TipoUsuario.usuario && !usuarioLogueado.getId().equals(id)) {
            return "redirect:/movimientos";
        }

        Usuario usuario = usuarioService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        model.addAttribute("usuario", usuario);
        model.addAttribute("movimientos", movimientoService.obtenerMovimientosPorUsuario(id));
        model.addAttribute("usuarioLogueado", usuarioLogueado);
        return "movimientos-usuario";
    }

    @PostMapping("/deposito")
    public String realizarDeposito(@RequestParam Long usuarioId,
            @RequestParam BigDecimal monto,
            Model model,
            HttpSession session) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        try {
            movimientoService.realizarDeposito(usuarioId, monto);
            return "redirect:/movimientos/usuario/" + usuarioId;
        } catch (IllegalArgumentException e) {
            Usuario usuario = usuarioService.obtenerPorId(usuarioId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            model.addAttribute("usuario", usuario);
            model.addAttribute("movimientos", movimientoService.obtenerMovimientosPorUsuario(usuarioId));
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuarioLogueado", usuarioLogueado);
            return "movimientos-usuario";
        }
    }

    @PostMapping("/retiro")
    public String realizarRetiro(@RequestParam Long usuarioId,
            @RequestParam BigDecimal monto,
            Model model,
            HttpSession session) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/";
        }

        try {
            movimientoService.realizarRetiro(usuarioId, monto);
            return "redirect:/movimientos/usuario/" + usuarioId;
        } catch (IllegalArgumentException e) {
            Usuario usuario = usuarioService.obtenerPorId(usuarioId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            model.addAttribute("usuario", usuario);
            model.addAttribute("movimientos", movimientoService.obtenerMovimientosPorUsuario(usuarioId));
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuarioLogueado", usuarioLogueado);
            return "movimientos-usuario";
        }
    }
}
