/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.pedido.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@FeignClient(
    name = "carrito-service",
    url = "${carrito.service.url}"
)
public interface CarritoClient {

    /** Devuelve el carrito del cliente o una vista vacía si todavía no existe. */
    @GetMapping("/api/carrito/{clienteId}")
    CarritoDTO obtenerCarrito(@PathVariable("clienteId") Long clienteId);

    /** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
    record CarritoDTO(
        Long clienteId,
        List<ItemCarritoDTO> items
    ) {}

    /** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
    record ItemCarritoDTO(
        Long id,
        Long productoId,
        String nombreProducto,
        String talla,
        Integer cantidad,
        BigDecimal precioUnitario
    ) {}
}
