/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.tiendazapatillas.productos.dto;

import java.math.BigDecimal;
import lombok.Data;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
@Data
public class ZapatillaResponseDTO {
    private Long id;
    private String nombre;
    private String marca;
    private BigDecimal precio;
    private Integer stock;
    private String categoriaNombre;
}
