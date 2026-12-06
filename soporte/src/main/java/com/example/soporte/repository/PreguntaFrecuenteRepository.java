/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.soporte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.soporte.model.PreguntaFrecuente;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface PreguntaFrecuenteRepository
        extends JpaRepository<PreguntaFrecuente, Long> {

    // Buscar todas las preguntas activas
    /** Busca registros según los criterios definidos por la consulta. */
    List<PreguntaFrecuente> findByActivaTrue();

    // Buscar preguntas activas por texto
    /** Busca registros según los criterios definidos por la consulta. */
    List<PreguntaFrecuente>
    findByActivaTrueAndPreguntaContainingIgnoreCase(String texto);
}
