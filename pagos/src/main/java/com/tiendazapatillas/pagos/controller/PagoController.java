/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */

package com.tiendazapatillas.pagos.controller;

import com.tiendazapatillas.pagos.dto.PagoRequestDTO;
import com.tiendazapatillas.pagos.model.Pago;
import com.tiendazapatillas.pagos.service.PagoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PagoController(PagoService service) {
        this.service = service;
    }

    // Cliente: Inicia un pago con sus productos y datos de facturación
    /** Registra el intento de pago con los datos de la compra. */
    @PostMapping("/iniciar")
    public ResponseEntity<Pago> iniciarPago(
            @Valid @RequestBody PagoRequestDTO pago) {

        return ResponseEntity.status(201)
                .body(service.iniciarPago(pago));
    }

    // Sistema: Procesa el pago y, si se aprueba, descuenta el inventario
    /** Procesa el pago indicado y devuelve su resultado. */
    @PostMapping("/{id}/procesar")
    public ResponseEntity<Pago> procesarPago(
            @PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean aprobado) {

        return ResponseEntity.ok(service.procesarPago(id, aprobado));
    }

    // Cliente: Historial de sus pagos
    /** Devuelve los pagos registrados para el usuario indicado. */
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Pago>> historialUsuario(
            @PathVariable Long usuarioId) {

        return ResponseEntity.ok(
                service.obtenerHistorialUsuario(usuarioId));
    }

    // Administrador: Visualizar pagos por estado
    /** Devuelve los pagos que coinciden con el estado indicado. */
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Pago>> pagosPorEstado(
            @PathVariable String estado) {

        return ResponseEntity.ok(
                service.obtenerPagosPorEstado(estado));
    }

    // Cliente: Descargar comprobante
    /** Devuelve el comprobante asociado al pago indicado. */
    @GetMapping("/{id}/comprobante/pdf")
    public ResponseEntity<Map<String, String>> descargarComprobante(
            @PathVariable Long id) {

        return ResponseEntity.ok(Map.of(
                "mensaje", "Descargando comprobante tributario en PDF para el pago " + id,
                "status", "Exitoso"
        ));
    }
}
