package com.example.bibliotecababilonia.repository;

import com.example.bibliotecababilonia.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Integer> {
    List<Prestamo> findByEstadoPrestamo(String estadoPrestamo);
}