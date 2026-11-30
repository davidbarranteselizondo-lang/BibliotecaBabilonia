package com.example.bibliotecababilonia.controller;

import com.example.bibliotecababilonia.model.Libro;
import com.example.bibliotecababilonia.service.LibroService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    private boolean sinSesion(HttpSession session) {
        return session.getAttribute("usuarioLogueado") == null;
    }

    @GetMapping
    public String listarLibros(@RequestParam(required = false) String filtro,
                               HttpSession session,
                               Model model) {
        if (sinSesion(session)) {
            return "redirect:/login";
        }
        model.addAttribute("filtro", filtro == null ? "" : filtro);
        model.addAttribute("libros", libroService.listar(filtro));
        if (!model.containsAttribute("libro")) {
            model.addAttribute("libro", new Libro());
        }
        return "libros";
    }

    @GetMapping("/editar/{id}")
    public String editarLibro(@PathVariable Integer id,
                              HttpSession session,
                              Model model,
                              RedirectAttributes ra) {
        if (sinSesion(session)) {
            return "redirect:/login";
        }
        try {
            model.addAttribute("libro", libroService.buscarPorId(id));
            model.addAttribute("libros", libroService.listar(null));
            model.addAttribute("filtro", "");
            return "libros";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/libros";
        }
    }

    @PostMapping("/guardar")
    public String guardarLibro(@ModelAttribute Libro libro,
                               HttpSession session,
                               RedirectAttributes ra) {
        if (sinSesion(session)) {
            return "redirect:/login";
        }
        try {
            libroService.guardar(libro);
            ra.addFlashAttribute("exito", "Libro guardado correctamente.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/libros";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarLibro(@PathVariable Integer id,
                                HttpSession session,
                                RedirectAttributes ra) {
        if (sinSesion(session)) {
            return "redirect:/login";
        }
        try {
            libroService.eliminar(id);
            ra.addFlashAttribute("exito", "Libro eliminado correctamente.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/libros";
    }
}