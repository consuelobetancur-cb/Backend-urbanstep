/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.tiendazapatillas.resenas.controller;

import com.tiendazapatillas.resenas.model.Resena;
import com.tiendazapatillas.resenas.service.ResenaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final ResenaService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ResenaController(ResenaService service) {
        this.service = service;
    }

    // http://localhost:8091/swagger-ui/index.html

    // Comprador: Dejar valoración 
    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    public ResponseEntity<Resena> crear(@Valid @RequestBody Resena resena) {
        return ResponseEntity.status(201).body(service.crearResena(resena));
    }

    // Cliente: Consultar y filtrar opiniones 
    /** Consulta las reseñas asociadas a la zapatilla indicada. */
    @GetMapping("/zapatilla/{zapatillaId}")
    public ResponseEntity<List<Resena>> obtenerPorZapatilla(
            @PathVariable Long zapatillaId,
            @RequestParam(required = false) Integer puntuacion) {
        return ResponseEntity.ok(service.obtenerResenasPorZapatilla(zapatillaId, puntuacion));
    }

    // Administrador: Ver pendientes de moderación
    /** Consulta las reseñas que esperan moderación. */
    @GetMapping("/pendientes")
    public ResponseEntity<List<Resena>> obtenerPendientes() {
        return ResponseEntity.ok(service.obtenerResenasPendientes());
    }

    // Administrador: Aprobar o rechazar 
    /** Envía la decisión de moderación y actualiza las reseñas. */
    @PatchMapping("/{id}/moderar")
    public ResponseEntity<Resena> moderar(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        String nuevoEstado = request.get("estado");
        if (nuevoEstado == null || nuevoEstado.isEmpty()) {
            throw new IllegalArgumentException("El campo 'estado' es obligatorio");
        }
        
        return ResponseEntity.ok(service.moderarResena(id, nuevoEstado));
    }
}
