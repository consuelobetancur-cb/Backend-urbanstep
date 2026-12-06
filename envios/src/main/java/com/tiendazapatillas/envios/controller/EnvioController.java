/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.tiendazapatillas.envios.controller;

import com.tiendazapatillas.envios.model.Envio;
import com.tiendazapatillas.envios.service.EnvioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/envios")
public class EnvioController {

    private final EnvioService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public EnvioController(EnvioService service) {
        this.service = service;
    }

    // http://localhost:8096/swagger-ui/index.html


    // ============================================================
    // ADMINISTRADOR: LISTAR TODOS LOS ENVÍOS
    // ============================================================

    /** Consulta los envíos registrados. */
    @GetMapping
    public ResponseEntity<List<Envio>> listarEnvios() {
        return ResponseEntity.ok(service.listarEnvios());
    }


    // ============================================================
    // CLIENTE: COTIZAR COSTO DE ENVÍO
    // ============================================================

    /** Solicita el costo de envío para el destino indicado. */
    @GetMapping("/cotizar")
    public ResponseEntity<Map<String, Object>> cotizar(
            @RequestParam String region,
            @RequestParam String comuna) {

        return ResponseEntity.ok(
                service.cotizarEnvio(region, comuna)
        );
    }


    // ============================================================
    // SISTEMA: CREAR REGISTRO DE ENVÍO
    // ============================================================

    /** Valida y registra los datos enviados. */
    @PostMapping
    public ResponseEntity<Envio> registrar(
            @Valid @RequestBody Envio envio) {

        return ResponseEntity
                .status(201)
                .body(service.crearEnvio(envio));
    }


    // ============================================================
    // CLIENTE: CONSULTAR ENVÍO POR PEDIDO
    // ============================================================

    /** Consulta el estado del envío asociado al pedido. */
    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<Envio> consultarEstado(
            @PathVariable Long pedidoId) {

        return ResponseEntity.ok(
                service.consultarPorPedido(pedidoId)
        );
    }


    // ============================================================
    // ADMINISTRADOR: ASIGNAR COURIER Y TRACKING
    // ============================================================

    /** Guarda el transportista y el número de seguimiento del envío. */
    @PatchMapping("/{id}/tracking")
    public ResponseEntity<Envio> asignarTracking(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String courier = request.get("courier");
        String tracking = request.get("trackingNumber");

        if (courier == null || courier.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El courier es obligatorio"
            );
        }

        if (tracking == null || tracking.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El tracking number es obligatorio"
            );
        }

        return ResponseEntity.ok(
                service.asignarTracking(
                        id,
                        courier.trim(),
                        tracking.trim()
                )
        );
    }


    // ============================================================
    // ADMINISTRADOR / COURIER:
    // ACTUALIZAR ESTADO E INCIDENCIAS
    // ============================================================

    /** Guarda el nuevo estado del registro indicado. */
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Envio> actualizarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String estado = request.get("estado");
        String incidencia = request.get("incidencia");

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio"
            );
        }

        return ResponseEntity.ok(
                service.actualizarEstado(
                        id,
                        estado,
                        incidencia
                )
        );
    }


    // ============================================================
    // ADMINISTRADOR: GENERAR ETIQUETA
    // ============================================================

    /** Solicita la etiqueta del envío. */
    @GetMapping("/{id}/etiqueta")
    public ResponseEntity<Map<String, String>> generarEtiqueta(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Etiqueta generada exitosamente",

                        "url_descarga",
                        "http://localhost:8096/api/envios/"
                                + id
                                + "/etiqueta/descargar-pdf"
                )
        );
    }
}
