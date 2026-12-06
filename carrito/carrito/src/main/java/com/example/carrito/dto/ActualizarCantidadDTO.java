/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.carrito.dto;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ActualizarCantidadDTO {

    private Integer cantidad;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ActualizarCantidadDTO() {
    }

    /** Devuelve el valor de cantidad. */
    public Integer getCantidad() {
        return cantidad;
    }

    /** Asigna el valor de cantidad. */
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
