/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.reportes.dto;

import java.math.BigDecimal;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public record ReportePedidosDTO(
        Long id,
        Long clienteId,
        BigDecimal total,
        String estado,
        String fechaCreacion
) {
}
