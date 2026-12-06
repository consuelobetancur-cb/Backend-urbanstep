/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */

package com.tiendazapatillas.productos.controller;

import com.tiendazapatillas.productos.model.Promocion;
import com.tiendazapatillas.productos.service.PromocionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/promociones")
public class PromocionController {

    private final PromocionService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PromocionController(PromocionService service) {
        this.service = service;
    }

    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    public ResponseEntity<Promocion> crear(
            @Valid @RequestBody Promocion promocion) {

        return ResponseEntity.status(201)
            .body(service.crearPromocion(promocion));
    }

    /** Consulta las promociones habilitadas. */
    @GetMapping("/activas")
    public ResponseEntity<List<Promocion>> obtenerActivas() {
        return ResponseEntity.ok(
            service.obtenerPromocionesActivas()
        );
    }

    /** Comprueba que el cupón exista y pueda utilizarse. */
    @GetMapping("/validar/{codigo}")
    public ResponseEntity<Map<String, Object>> validarCupon(
            @PathVariable String codigo) {

        Promocion promocion = service.validarCupon(codigo);

        return ResponseEntity.ok(Map.of(
            "valido", true,
            "descuento", promocion.getPorcentajeDescuento(),
            "descripcion", promocion.getDescripcion()
        ));
    }

    /** Deshabilita el registro indicado sin eliminarlo. */
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<Void> desactivar(
            @PathVariable Long id) {

        service.desactivarPromocion(id);

        return ResponseEntity.noContent().build();
    }
}
