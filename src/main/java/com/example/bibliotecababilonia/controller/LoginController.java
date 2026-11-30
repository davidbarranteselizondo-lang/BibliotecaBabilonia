package com.example.bibliotecababilonia.controller;

import com.example.bibliotecababilonia.model.Usuario;
import com.example.bibliotecababilonia.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class LoginController {

    private final UsuarioRepository usuarioRepository;

    public LoginController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/login")
    public String mostrarLogin(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Correo o contraseña incorrectos.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String correo,
                                @RequestParam String contrasena,
                                HttpSession session,
                                Model model) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(correo.trim());
        if (usuarioOpt.isEmpty() || !usuarioOpt.get().getContrasena().equals(contrasena)) {
            model.addAttribute("error", "Credenciales inválidas.");
            return "login";
        }

        Usuario usuario = usuarioOpt.get();
        session.setAttribute("usuarioLogueado", usuario);
        session.setAttribute("rolNombre", usuario.getRol().getNombreRol());
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}