package com.example.bibliotecababilonia.controller;

import com.example.bibliotecababilonia.model.Prestamo;
import com.example.bibliotecababilonia.repository.UsuarioRepository;
import com.example.bibliotecababilonia.service.LibroService;
import com.example.bibliotecababilonia.service.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final LibroService libroService;
    private final UsuarioRepository usuarioRepository;

    public PrestamoController(PrestamoService prestamoService,
                              LibroService libroService,
                              UsuarioRepository usuarioRepository) {
        this.prestamoService = prestamoService;
        this.libroService = libroService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public String listarPrestamos(Model model) {
        model.addAttribute("prestamos", prestamoService.listarTodos());
        model.addAttribute("prestamo", new Prestamo());
        model.addAttribute("libros", libroService.listarTodos());
        model.addAttribute("usuarios", usuarioRepository.findAll());
        return "prestamos";
    }

    @PostMapping("/registrar")
    public String registrarPrestamo(@ModelAttribute Prestamo prestamo) {
        prestamoService.registrarPrestamo(prestamo);
        return "redirect:/prestamos";
    }

    @PostMapping("/{id}/devolver")
    public String devolverLibro(@PathVariable Integer id) {
        prestamoService.devolverLibro(id);
        return "redirect:/prestamos";
    }
}