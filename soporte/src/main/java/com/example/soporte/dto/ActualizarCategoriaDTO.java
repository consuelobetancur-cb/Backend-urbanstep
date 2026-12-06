/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.soporte.dto;


import jakarta.validation.constraints.NotBlank;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ActualizarCategoriaDTO {

    @NotBlank
    private String categoria;

    /** Devuelve el valor de categoria. */
    public String getCategoria() { return categoria; }
    /** Asigna el valor de categoria. */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
