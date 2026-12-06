/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.pedido.dto;

import com.example.pedido.enums.EstadoPedido;

import jakarta.validation.constraints.NotNull;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ActualizarEstadoDTO {

    @NotNull
    private EstadoPedido estado;

    /** Devuelve el valor de estado. */
    public EstadoPedido getEstado() { return estado; }

    /** Asigna el valor de estado. */
    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }
}
