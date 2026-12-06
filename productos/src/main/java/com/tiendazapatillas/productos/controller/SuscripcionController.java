/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */

package com.tiendazapatillas.productos.controller;

import com.tiendazapatillas.productos.model.Suscripcion;
import com.tiendazapatillas.productos.service.SuscripcionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/suscripciones")
public class SuscripcionController {

    private final SuscripcionService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public SuscripcionController(SuscripcionService service) {
        this.service = service;
    }

    /** Registra el correo para recibir novedades de la tienda. */
    @PostMapping
    public ResponseEntity<Map<String, String>> suscribir(
            @Valid @RequestBody Suscripcion request) {

        Suscripcion suscripcion =
            service.suscribir(request.getCorreo());

        return ResponseEntity.status(201).body(Map.of(
            "mensaje", "Suscripción exitosa",
            "correo", suscripcion.getCorreo()
        ));
    }
}
