/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.soporte.dto;
import jakarta.validation.constraints.NotBlank;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ActualizarEstadoDTO {

    @NotBlank
    private String estado;

    /** Devuelve el valor de estado. */
    public String getEstado() { return estado; }
    /** Asigna el valor de estado. */
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
