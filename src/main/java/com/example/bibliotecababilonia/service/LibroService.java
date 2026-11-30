package com.example.bibliotecababilonia.service;

import com.example.bibliotecababilonia.model.Libro;
import com.example.bibliotecababilonia.repository.LibroRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar(String filtro) {
        List<Libro> todos = libroRepository.findAll();
        if (filtro == null || filtro.isBlank()) {
            return todos;
        }
        String f = filtro.trim().toLowerCase(Locale.ROOT);
        return todos.stream()
                .filter(l -> (l.getTitulo() != null && l.getTitulo().toLowerCase(Locale.ROOT).contains(f))
                        || (l.getAutor() != null && l.getAutor().toLowerCase(Locale.ROOT).contains(f))
                        || (l.getIsbn() != null && l.getIsbn().toLowerCase(Locale.ROOT).contains(f))
                        || (l.getCategoria() != null && l.getCategoria().toLowerCase(Locale.ROOT).contains(f)))
                .toList();
    }

    public Libro guardar(Libro libro) {
        if (libro.getTitulo() == null || libro.getTitulo().isBlank()
                || libro.getAutor() == null || libro.getAutor().isBlank()
                || libro.getIsbn() == null || libro.getIsbn().isBlank()
                || libro.getCategoria() == null || libro.getCategoria().isBlank()) {
            throw new IllegalArgumentException("Todos los campos del libro son obligatorios.");
        }
        if (libro.getCopiasDisponibles() == null || libro.getCopiasDisponibles() < 0) {
            throw new IllegalArgumentException("Las copias disponibles no pueden ser negativas.");
        }
        try {
            return libroRepository.save(libro);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Ya existe un libro registrado con ese ISBN.");
        }
    }

    public Libro buscarPorId(Integer id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El libro solicitado no existe."));
    }

    public void eliminar(Integer id) {
        if (!libroRepository.existsById(id)) {
            throw new IllegalArgumentException("No se puede eliminar: el libro no existe.");
        }
        try {
            libroRepository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("No se puede eliminar el libro porque tiene préstamos asociados.");
        }
    }
}