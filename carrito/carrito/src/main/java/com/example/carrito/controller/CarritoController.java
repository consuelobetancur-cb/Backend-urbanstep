/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.carrito.controller;

import com.example.carrito.dto.*;
import com.example.carrito.service.CarritoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    // http://localhost:8081/swagger-ui/index.html
    // Agregar zapatillas al carrito
    /** Añade el producto validando sus datos y la disponibilidad necesaria. */
    @PostMapping("/{clienteId}/items")
    public ResponseEntity<CarritoResponseDTO> agregarProducto(
            @PathVariable Long clienteId,
            @Valid @RequestBody ItemCarritoRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carritoService.agregarProducto(clienteId, request));
    }

    // Visualizar productos del carrito
    /** Devuelve el carrito del cliente o una vista vacía si todavía no existe. */
    @GetMapping("/{clienteId}")
    public ResponseEntity<CarritoResponseDTO> obtenerCarrito(
            @PathVariable Long clienteId) {

        return ResponseEntity.ok(
                carritoService.obtenerCarrito(clienteId));
    }

    //  Eliminar zapatilla del carrito
    /** Retira el producto indicado del carrito del cliente. */
    @DeleteMapping("/{clienteId}/items/{itemId}")
    public ResponseEntity<Void> eliminarProducto(
            @PathVariable Long clienteId,
            @PathVariable Long itemId) {

        carritoService.eliminarProducto(clienteId, itemId);

        return ResponseEntity.noContent().build();
    }

    // Actualizar cantidad de zapatillas
    /** Actualiza las unidades del producto indicado. */
    @PutMapping("/{clienteId}/items/{itemId}/cantidad")
    public ResponseEntity<CarritoResponseDTO> actualizarCantidad(
            @PathVariable Long clienteId,
            @PathVariable Long itemId,
            @Valid @RequestBody ActualizarCantidadDTO request) {

        return ResponseEntity.ok(
                carritoService.actualizarCantidad(
                        clienteId, itemId, request));
    }

    // Modificar talla de zapatillas
    /** Cambia la talla del producto indicado. */
    @PutMapping("/{clienteId}/items/{itemId}/talla")
    public ResponseEntity<CarritoResponseDTO> actualizarTalla(
            @PathVariable Long clienteId,
            @PathVariable Long itemId,
            @Valid @RequestBody ActualizarTallaDTO request) {

        return ResponseEntity.ok(
                carritoService.actualizarTalla(
                        clienteId, itemId, request));
    }

    //  Vaciar completamente el carrito
    /** Solicita confirmación antes de eliminar todos los productos del carrito. */
    @DeleteMapping("/{clienteId}/vaciar")
    public ResponseEntity<Void> vaciarCarrito(
            @PathVariable Long clienteId) {

        carritoService.vaciarCarrito(clienteId);

        return ResponseEntity.noContent().build();
    }
}
