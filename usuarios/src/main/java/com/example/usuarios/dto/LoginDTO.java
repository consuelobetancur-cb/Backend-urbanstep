/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.usuarios.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class LoginDTO {

    @NotBlank
    @Email
    private String correo;

    @NotBlank
    private String password;

    /** Devuelve el valor de correo. */
    public String getCorreo() { return correo; }
    /** Asigna el valor de correo. */
    public void setCorreo(String correo) { this.correo = correo; }

    /** Devuelve el valor de password. */
    public String getPassword() { return password; }
    /** Asigna el valor de password. */
    public void setPassword(String password) { this.password = password; }
}
