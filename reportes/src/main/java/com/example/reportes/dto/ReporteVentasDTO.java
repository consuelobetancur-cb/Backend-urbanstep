/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.reportes.dto;


import java.math.BigDecimal;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public record ReporteVentasDTO(
        String fechaInicio,
        String fechaFin,
        long cantidadPedidos,
        BigDecimal ingresosTotales
) {
}
