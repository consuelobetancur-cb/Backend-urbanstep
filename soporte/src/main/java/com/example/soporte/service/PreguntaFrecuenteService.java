/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.soporte.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.soporte.model.PreguntaFrecuente;
import com.example.soporte.repository.PreguntaFrecuenteRepository;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class PreguntaFrecuenteService {

    private final PreguntaFrecuenteRepository repository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PreguntaFrecuenteService(
            PreguntaFrecuenteRepository repository) {
        this.repository = repository;
    }

    // Listar todas las preguntas activas
    /** Consulta la colección de registros disponible. */
    public List<PreguntaFrecuente> listar() {
        return repository.findByActivaTrue();
    }

    // Buscar preguntas por texto
    /** Busca los registros que coinciden con el criterio recibido. */
    public List<PreguntaFrecuente> buscar(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return repository.findByActivaTrue();
        }

        return repository
                .findByActivaTrueAndPreguntaContainingIgnoreCase(texto);
    }

    // Crear una pregunta frecuente
    /** Registra un nuevo elemento con los datos recibidos. */
    public PreguntaFrecuente crear(PreguntaFrecuente pregunta) {

        pregunta.setId(null);

        return repository.save(pregunta);
    }
}
