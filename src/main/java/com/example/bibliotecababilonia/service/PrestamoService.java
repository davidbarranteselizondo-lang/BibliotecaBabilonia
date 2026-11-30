package com.example.bibliotecababilonia.service;

import com.example.bibliotecababilonia.model.Libro;
import com.example.bibliotecababilonia.model.Prestamo;
import com.example.bibliotecababilonia.repository.LibroRepository;
import com.example.bibliotecababilonia.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;

    public PrestamoService(PrestamoRepository prestamoRepository, LibroRepository libroRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
    }

    public List<Prestamo> listarTodos() {
        return prestamoRepository.findAll();
    }

    @Transactional
    public Prestamo registrarPrestamo(Prestamo prestamo) {
        if (prestamo.getLibro() == null || prestamo.getLibro().getIdLibro() == null) {
            throw new IllegalArgumentException("Debe seleccionar un libro.");
        }
        if (prestamo.getUsuario() == null || prestamo.getUsuario().getIdUsuario() == null) {
            throw new IllegalArgumentException("Debe seleccionar un usuario.");
        }
        if (prestamo.getFechaDevolucionPrevista() == null) {
            throw new IllegalArgumentException("Debe indicar la fecha de devolución prevista.");
        }

        Libro libro = libroRepository.findById(prestamo.getLibro().getIdLibro())
                .orElseThrow(() -> new IllegalArgumentException("Libro no encontrado."));

        if (libro.getCopiasDisponibles() == null || libro.getCopiasDisponibles() <= 0) {
            throw new IllegalArgumentException("No hay copias disponibles para este libro.");
        }

        libro.setCopiasDisponibles(libro.getCopiasDisponibles() - 1);
        libroRepository.save(libro);

        if (prestamo.getFechaPrestamo() == null) {
            prestamo.setFechaPrestamo(LocalDate.now());
        }
        prestamo.setEstadoPrestamo("ACTIVO");
        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public Prestamo devolverLibro(Integer idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado."));

        if (!"DEVUELTO".equalsIgnoreCase(prestamo.getEstadoPrestamo())) {
            prestamo.setFechaDevolucionReal(LocalDate.now());
            prestamo.setEstadoPrestamo("DEVUELTO");

            Libro libro = prestamo.getLibro();
            int actuales = libro.getCopiasDisponibles() == null ? 0 : libro.getCopiasDisponibles();
            libro.setCopiasDisponibles(actuales + 1);
            libroRepository.save(libro);
        }

        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public void eliminarPrestamo(Integer idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("El préstamo no existe."));
        if ("ACTIVO".equalsIgnoreCase(prestamo.getEstadoPrestamo())) {
            Libro libro = prestamo.getLibro();
            int actuales = libro.getCopiasDisponibles() == null ? 0 : libro.getCopiasDisponibles();
            libro.setCopiasDisponibles(actuales + 1);
            libroRepository.save(libro);
        }
        prestamoRepository.deleteById(idPrestamo);
    }
}