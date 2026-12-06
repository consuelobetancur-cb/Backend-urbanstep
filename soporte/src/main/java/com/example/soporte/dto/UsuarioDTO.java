/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.soporte.dto;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class UsuarioDTO {

    private Long id;
    private String nombre;
    private String correo;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public UsuarioDTO() {}

    /** Devuelve el valor de id. */
    public Long getId() { return id; }
    /** Asigna el valor de id. */
    public void setId(Long id) { this.id = id; }

    /** Devuelve el valor de nombre. */
    public String getNombre() { return nombre; }
    /** Asigna el valor de nombre. */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** Devuelve el valor de correo. */
    public String getCorreo() { return correo; }
    /** Asigna el valor de correo. */
    public void setCorreo(String correo) { this.correo = correo; }
}
