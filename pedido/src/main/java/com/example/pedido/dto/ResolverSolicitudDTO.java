/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.pedido.dto;

import com.example.pedido.enums.EstadoPostventa;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ResolverSolicitudDTO {

    @NotNull
    private EstadoPostventa estado;

    @Size(max = 1000)
    private String comentarioAdmin;

    /** Devuelve el valor de estado. */
    public EstadoPostventa getEstado() { return estado; }

    /** Asigna el valor de estado. */
    public void setEstado(EstadoPostventa estado) {
        this.estado = estado;
    }

    /** Devuelve el valor de comentario admin. */
    public String getComentarioAdmin() { return comentarioAdmin; }

    /** Asigna el valor de comentario admin. */
    public void setComentarioAdmin(String comentarioAdmin) {
        this.comentarioAdmin = comentarioAdmin;
    }
}
