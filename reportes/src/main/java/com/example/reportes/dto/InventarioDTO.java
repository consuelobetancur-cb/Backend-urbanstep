/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.reportes.dto;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public record InventarioDTO(
        Long id,
        Long zapatillaId,
        String talla,
        String sucursal,
        Integer cantidadDisponible
) {}
