/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.carrito.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
@Data
public class CarritoRequestDTO {

    @NotNull(message = "El ID del cliente es obligatorio")
    private Long clienteId;
}
