/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.usuarios.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class RegistroUsuarioDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(max = 100, message = "El apellido paterno admite hasta 100 caracteres")
    private String apellidoPaterno;

    @NotBlank(message = "El apellido materno es obligatorio")
    @Size(max = 100, message = "El apellido materno admite hasta 100 caracteres")
    private String apellidoMaterno;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    @NotBlank(message = "El RUT es obligatorio")
    private String rut;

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

    /** Devuelve el valor de password. */
    public String getPassword() { return password; }
    /** Asigna el valor de password. */
    public void setPassword(String password) { this.password = password; }

    /** Devuelve el valor de rut. */
    public String getRut() { return rut; }
    /** Asigna el valor de rut. */
    public void setRut(String rut) { this.rut = rut; }  
}
