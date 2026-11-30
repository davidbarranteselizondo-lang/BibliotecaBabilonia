package com.example.bibliotecababilonia.controller;

import com.example.bibliotecababilonia.model.Prestamo;
import com.example.bibliotecababilonia.repository.UsuarioRepository;
import com.example.bibliotecababilonia.service.LibroService;
import com.example.bibliotecababilonia.service.PrestamoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    private boolean esAdmin(HttpSession session) {
        Object rol = session.getAttribute("rolNombre");
        return rol != null && rol.toString().equalsIgnoreCase("Administrador");
    }

    @GetMapping
    public String listarPrestamos(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        model.addAttribute("prestamos", prestamoService.listarTodos());
        model.addAttribute("prestamo", new Prestamo());
        model.addAttribute("libros", libroService.listar(null));
        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("esAdmin", esAdmin(session));
        return "prestamos";
    }

    @PostMapping("/registrar")
    public String registrarPrestamo(@ModelAttribute Prestamo prestamo,
                                    HttpSession session,
                                    RedirectAttributes ra) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        try {
            prestamoService.registrarPrestamo(prestamo);
            ra.addFlashAttribute("exito", "Préstamo registrado correctamente.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/prestamos";
    }

    @PostMapping("/{id}/devolver")
    public String devolverLibro(@PathVariable Integer id,
                                HttpSession session,
                                RedirectAttributes ra) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        try {
            prestamoService.devolverLibro(id);
            ra.addFlashAttribute("exito", "Libro devuelto correctamente.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/prestamos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarPrestamo(@PathVariable Integer id,
                                   HttpSession session,
                                   RedirectAttributes ra) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        if (!esAdmin(session)) {
            ra.addFlashAttribute("error", "Solo un Administrador puede eliminar préstamos.");
            return "redirect:/prestamos";
        }
        try {
            prestamoService.eliminarPrestamo(id);
            ra.addFlashAttribute("exito", "Registro de préstamo eliminado.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/prestamos";
    }
}