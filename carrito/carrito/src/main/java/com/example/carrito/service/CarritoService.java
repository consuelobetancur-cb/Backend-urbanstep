/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.carrito.service;


import com.example.carrito.dto.*;
import java.util.List;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
public interface CarritoService {

    /** Devuelve el carrito del cliente o una vista vacía si todavía no existe. */
    CarritoResponseDTO obtenerCarrito(Long clienteId);

    /** Añade el producto validando sus datos y la disponibilidad necesaria. */
    CarritoResponseDTO agregarProducto(
        Long clienteId,
        ItemCarritoRequestDTO request
    );

    /** Retira el producto indicado del carrito del cliente. */
    void eliminarProducto(Long clienteId, Long itemId);

    /** Actualiza las unidades del producto indicado. */
    CarritoResponseDTO actualizarCantidad(
        Long clienteId,
        Long itemId,
        ActualizarCantidadDTO request
    );

    /** Cambia la talla del producto indicado. */
    CarritoResponseDTO actualizarTalla(
        Long clienteId,
        Long itemId,
        ActualizarTallaDTO request
    );

    /** Solicita confirmación antes de eliminar todos los productos del carrito. */
    void vaciarCarrito(Long clienteId);
}
