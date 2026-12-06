/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.tiendazapatillas.productos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tiendazapatillas.productos.model.Categoria;
import com.tiendazapatillas.productos.service.CategoriaService;

import jakarta.validation.Valid;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/categoria")
public class CategoriaController {

    private final CategoriaService categoriaService;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // http://localhost:8080/swagger-ui/index.html

    /** Consulta todos los registros disponibles. */
    @GetMapping
    public ResponseEntity<List<Categoria>> obtenerTodas() {
        return ResponseEntity.ok(categoriaService.obtenerTodas());
    }

    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
        return ResponseEntity.status(201).body(categoriaService.guardar(categoria));
    }
}
