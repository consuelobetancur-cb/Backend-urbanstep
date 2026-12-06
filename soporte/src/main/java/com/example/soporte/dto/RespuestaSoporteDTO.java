/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.soporte.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class RespuestaSoporteDTO {

    private Long administradorId;

    @NotBlank
    @Size(max = 10000, message = "La respuesta admite hasta 10000 caracteres")
    private String mensaje;

    /** Devuelve el valor de administrador id. */
    public Long getAdministradorId() {
        return administradorId;
    }

    /** Asigna el valor de administrador id. */
    public void setAdministradorId(Long administradorId) {
        this.administradorId = administradorId;
    }

    /** Devuelve el valor de mensaje. */
    public String getMensaje() { return mensaje; }
    /** Asigna el valor de mensaje. */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
