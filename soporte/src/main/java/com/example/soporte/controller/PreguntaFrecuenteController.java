/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.soporte.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.soporte.model.PreguntaFrecuente;
import com.example.soporte.service.PreguntaFrecuenteService;

import java.util.List;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/soporte/faq")
public class PreguntaFrecuenteController {

    private final PreguntaFrecuenteService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PreguntaFrecuenteController(
            PreguntaFrecuenteService service) {
        this.service = service;
    }

    // http://localhost:8086/swagger-ui/index.html
    
    /** Consulta la colección de registros disponible. */
    @GetMapping
    public List<PreguntaFrecuente> listar() {
        return service.listar();
    }

    /** Busca los registros que coinciden con el criterio recibido. */
    @GetMapping("/buscar")
    public List<PreguntaFrecuente> buscar(
            @RequestParam(defaultValue = "") String texto) {
        return service.buscar(texto);
    }

    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreguntaFrecuente crear(
            @Valid @RequestBody PreguntaFrecuente pregunta) {
        return service.crear(pregunta);
    }
}
