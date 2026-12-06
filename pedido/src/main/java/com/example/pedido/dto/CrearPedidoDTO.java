/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.example.pedido.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class CrearPedidoDTO {

    @NotNull
    private Long clienteId;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal costoEnvio;

    @NotBlank
    private String metodoEnvio;

    /** Devuelve el valor de cliente id. */
    public Long getClienteId() {
        return clienteId;
    }

    /** Asigna el valor de cliente id. */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /** Devuelve el valor de costo envio. */
    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }

    /** Asigna el valor de costo envio. */
    public void setCostoEnvio(BigDecimal costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    /** Devuelve el valor de metodo envio. */
    public String getMetodoEnvio() {
        return metodoEnvio;
    }

    /** Asigna el valor de metodo envio. */
    public void setMetodoEnvio(String metodoEnvio) {
        this.metodoEnvio = metodoEnvio;
    }
}
