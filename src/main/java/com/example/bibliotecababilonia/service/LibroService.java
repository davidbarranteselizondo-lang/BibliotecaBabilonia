package com.example.bibliotecababilonia.service;

import com.example.bibliotecababilonia.model.Libro;
import com.example.bibliotecababilonia.repository.LibroRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    public Libro guardar(Libro libro) {
        return libroRepository.save(libro);
    }

    public Libro buscarPorId(Integer id) {
        return libroRepository.findById(id).orElse(null);
    }
}