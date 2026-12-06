/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.example.carrito.dto;

import lombok.Data;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
@Data
public class InventarioDTO {

    private Long id;
    private Long zapatillaId;
    private String talla;
    private String sucursal;
    private Integer cantidadDisponible;
    private Integer umbralMinimo;
}
