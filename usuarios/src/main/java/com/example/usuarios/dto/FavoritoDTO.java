/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.usuarios.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class FavoritoDTO {

    @NotNull(message = "El ID del producto es obligatorio")
    @Positive(message = "El ID del producto debe ser positivo")
    private Long productoId;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public FavoritoDTO() {
    }

    /** Devuelve el valor de producto id. */
    public Long getProductoId() {
        return productoId;
    }

    /** Asigna el valor de producto id. */
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }
}
