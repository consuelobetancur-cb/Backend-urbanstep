/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.reportes.dto;


/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public record ProductoVendidoDTO(
        Long productoId,
        String nombreProducto,
        long unidadesVendidas
) {
}
