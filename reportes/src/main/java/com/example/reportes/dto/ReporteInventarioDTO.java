/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.reportes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public record ReporteInventarioDTO(
        @JsonProperty("id") Long productoId,
        String nombre,
        Integer stock,
        CategoriaDTO categoria
) {}
