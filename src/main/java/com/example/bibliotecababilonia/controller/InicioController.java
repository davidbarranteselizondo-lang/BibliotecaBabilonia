package com.example.bibliotecababilonia.controller;

import com.example.bibliotecababilonia.repository.LibroRepository;
import com.example.bibliotecababilonia.repository.PrestamoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public InicioController(LibroRepository libroRepository, PrestamoRepository prestamoRepository) {
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", session.getAttribute("usuarioLogueado"));
        model.addAttribute("rol", session.getAttribute("rolNombre"));
        model.addAttribute("totalLibros", libroRepository.count());
        model.addAttribute("totalPrestamos", prestamoRepository.count());
        return "index";
    }
}