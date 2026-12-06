/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */

package com.tiendazapatillas.productos.controller;

import com.tiendazapatillas.productos.dto.DescuentoInventarioDTO;
import com.tiendazapatillas.productos.model.Inventario;
import com.tiendazapatillas.productos.model.MovimientoInventario;
import com.tiendazapatillas.productos.service.InventarioService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/inventario")
public class InventarioController {

    private final InventarioService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public InventarioController(InventarioService service) {
        this.service = service;
    }

    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    public ResponseEntity<Inventario> crear(
            @Valid @RequestBody Inventario inventario) {

        return ResponseEntity.status(201)
                .body(service.registrarProducto(inventario));
    }

    /** Consulta las existencias asociadas a la zapatilla. */
    @GetMapping("/zapatilla/{zapatillaId}")
    public ResponseEntity<List<Inventario>> consultarStock(
            @PathVariable Long zapatillaId) {

        return ResponseEntity.ok(
                service.consultarDisponibilidad(zapatillaId));
    }

    /** Consulta las unidades disponibles para la zapatilla y talla indicadas. */
    @GetMapping("/zapatilla/{zapatillaId}/talla/{talla}")
    public ResponseEntity<Inventario> consultarStockPorTalla(
            @PathVariable Long zapatillaId,
            @PathVariable String talla) {

        return ResponseEntity.ok(
                service.consultarStockPorTalla(zapatillaId, talla));
    }

    /** Consulta el inventario que está por debajo de su umbral mínimo. */
    @GetMapping("/critico")
    public ResponseEntity<List<Inventario>> obtenerStockCritico() {
        return ResponseEntity.ok(service.obtenerStockCritico());
    }

    /** Valida y guarda la entrada o salida, actualizando las existencias del registro. */
    @PostMapping("/{id}/movimiento")
    public ResponseEntity<Inventario> registrarMovimiento(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        Object tipoObjeto = request.get("tipoMovimiento");
        Object cantidadObjeto = request.get("cantidad");
        Object observacionObjeto = request.get("observacion");

        if (!(tipoObjeto instanceof String tipo)
                || !(cantidadObjeto instanceof Number numero)) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento y la cantidad son obligatorios");
        }

        Integer cantidad = numero.intValue();

        String observacion = observacionObjeto instanceof String texto
                ? texto
                : null;

        return ResponseEntity.ok(
                service.registrarMovimiento(id, tipo, cantidad, observacion));
    }

    /** Consulta los movimientos del registro de inventario. */
    @GetMapping("/{id}/historial")
    public ResponseEntity<List<MovimientoInventario>> consultarHistorial(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.obtenerHistorial(id));
    }

    /** Consulta los registros actuales de inventario. */
    @GetMapping
    public ResponseEntity<List<Inventario>> listarInventario() {
        return ResponseEntity.ok(service.listarInventario());
    }

    // Descontar productos cuando un pago es aprobado
    /** Descuenta las cantidades solicitadas del inventario. */
    @PostMapping("/descontar")
    public ResponseEntity<List<Inventario>> descontarProductos(
            @RequestBody List<DescuentoInventarioDTO> productos) {

        return ResponseEntity.ok(
                service.descontarProductos(productos));
    }
}
