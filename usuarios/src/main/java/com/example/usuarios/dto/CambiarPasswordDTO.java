/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class CambiarPasswordDTO {
    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
    private String password;

    /** Devuelve el valor de password. */
    public String getPassword() { return password; }
    /** Asigna el valor de password. */
    public void setPassword(String password) { this.password = password; }
}
