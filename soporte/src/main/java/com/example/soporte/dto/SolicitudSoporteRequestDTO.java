/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.soporte.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class SolicitudSoporteRequestDTO {

    private Long clienteId;

    @NotBlank
    private String nombre;

    @NotBlank
    @Email
    private String correo;

    @NotBlank
    private String asunto;

    @NotBlank
    private String mensaje;

    private String categoria;

    /** Devuelve el valor de cliente id. */
    public Long getClienteId() { return clienteId; }
    /** Asigna el valor de cliente id. */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /** Devuelve el valor de nombre. */
    public String getNombre() { return nombre; }
    /** Asigna el valor de nombre. */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** Devuelve el valor de correo. */
    public String getCorreo() { return correo; }
    /** Asigna el valor de correo. */
    public void setCorreo(String correo) { this.correo = correo; }

    /** Devuelve el valor de asunto. */
    public String getAsunto() { return asunto; }
    /** Asigna el valor de asunto. */
    public void setAsunto(String asunto) { this.asunto = asunto; }

    /** Devuelve el valor de mensaje. */
    public String getMensaje() { return mensaje; }
    /** Asigna el valor de mensaje. */
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    /** Devuelve el valor de categoria. */
    public String getCategoria() { return categoria; }
    /** Asigna el valor de categoria. */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
