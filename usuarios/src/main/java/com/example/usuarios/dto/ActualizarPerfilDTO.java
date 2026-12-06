/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ActualizarPerfilDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Size(max = 100, message = "El apellido paterno admite hasta 100 caracteres")
    private String apellidoPaterno;

    @Size(max = 100, message = "El apellido materno admite hasta 100 caracteres")
    private String apellidoMaterno;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    private String correo;

    @NotBlank(message = "El RUT es obligatorio")
    private String rut;

    private String region;
    private String comuna;
    private String direccion;
    private String referencias;

    /** Devuelve el valor de nombre. */
    public String getNombre() { return nombre; }
    /** Asigna el valor de nombre. */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** Devuelve el valor de apellido paterno. */
    public String getApellidoPaterno() { return apellidoPaterno; }
    /** Asigna el valor de apellido paterno. */
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }

    /** Devuelve el valor de apellido materno. */
    public String getApellidoMaterno() { return apellidoMaterno; }
    /** Asigna el valor de apellido materno. */
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }

    /** Devuelve el valor de correo. */
    public String getCorreo() { return correo; }
    /** Asigna el valor de correo. */
    public void setCorreo(String correo) { this.correo = correo; }

    /** Devuelve el valor de rut. */
    public String getRut() { return rut; }
    /** Asigna el valor de rut. */
    public void setRut(String rut) { this.rut = rut; }

    /** Devuelve el valor de region. */
    public String getRegion() { return region; }
    /** Asigna el valor de region. */
    public void setRegion(String region) { this.region = region; }

    /** Devuelve el valor de comuna. */
    public String getComuna() { return comuna; }
    /** Asigna el valor de comuna. */
    public void setComuna(String comuna) { this.comuna = comuna; }

    /** Devuelve el valor de direccion. */
    public String getDireccion() { return direccion; }
    /** Asigna el valor de direccion. */
    public void setDireccion(String direccion) { this.direccion = direccion; }

    /** Devuelve el valor de referencias. */
    public String getReferencias() { return referencias; }
    /** Asigna el valor de referencias. */
    public void setReferencias(String referencias) { this.referencias = referencias; }
}
