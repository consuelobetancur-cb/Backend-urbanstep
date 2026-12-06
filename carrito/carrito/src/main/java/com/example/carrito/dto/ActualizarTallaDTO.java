/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.carrito.dto;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ActualizarTallaDTO {

    private String talla;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ActualizarTallaDTO() {
    }

    /** Devuelve el valor de talla. */
    public String getTalla() {
        return talla;
    }

    /** Asigna el valor de talla. */
    public void setTalla(String talla) {
        this.talla = talla;
    }
}
