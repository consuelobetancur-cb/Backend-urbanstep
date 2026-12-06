/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.pedido.dto;

import jakarta.validation.constraints.*;
import java.util.List;

import com.example.pedido.enums.TipoSolicitud;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class CrearSolicitudPostventaDTO {

    @NotNull
    private Long clienteId;

    @NotNull
    private Long pedidoId;

    @NotNull
    private TipoSolicitud tipo;

    @NotBlank
    @Size(max = 1000)
    private String motivo;

    @Size(max = 3)
    private List<@NotBlank String> fotos;

    /** Devuelve el valor de cliente id. */
    public Long getClienteId() { return clienteId; }
    /** Asigna el valor de cliente id. */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /** Devuelve el valor de pedido id. */
    public Long getPedidoId() { return pedidoId; }
    /** Asigna el valor de pedido id. */
    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    /** Devuelve el valor de tipo. */
    public TipoSolicitud getTipo() { return tipo; }
    /** Asigna el valor de tipo. */
    public void setTipo(TipoSolicitud tipo) { this.tipo = tipo; }

    /** Devuelve el valor de motivo. */
    public String getMotivo() { return motivo; }
    /** Asigna el valor de motivo. */
    public void setMotivo(String motivo) { this.motivo = motivo; }

    /** Devuelve el valor de fotos. */
    public List<String> getFotos() { return fotos; }
    /** Asigna el valor de fotos. */
    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }
}
