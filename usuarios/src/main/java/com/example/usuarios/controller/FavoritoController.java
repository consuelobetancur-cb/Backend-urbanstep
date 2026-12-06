/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.usuarios.controller;

import com.example.usuarios.dto.FavoritoDTO;
import com.example.usuarios.service.FavoritoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/usuarios/{usuarioId}/favoritos")
public class FavoritoController {

    private final FavoritoService favoritoService;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public FavoritoController(FavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    /** Añade el elemento indicado con los datos recibidos. */
    @PostMapping
    public ResponseEntity<Map<String, Object>> agregar(
            @PathVariable Long usuarioId,
            @Valid @RequestBody FavoritoDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(favoritoService.agregar(usuarioId, dto));
    }

    /** Consulta la colección de registros disponible. */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listar(
            @PathVariable Long usuarioId) {

        return ResponseEntity.ok(
            favoritoService.listar(usuarioId)
        );
    }

    /** Elimina el elemento indicado. */
    @DeleteMapping("/{productoId}")
    public ResponseEntity<Map<String, Object>> eliminar(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId) {

        return ResponseEntity.ok(
            favoritoService.eliminar(usuarioId, productoId)
        );
    }
}
