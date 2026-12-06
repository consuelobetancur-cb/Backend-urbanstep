/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.usuarios.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String rut;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido_paterno", nullable = false, length = 100)
    private String apellidoPaterno = "";

    @Column(name = "apellido_materno", nullable = false, length = 100)
    private String apellidoMaterno = "";

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(nullable = false)
    private String password;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(length = 200)
    private String direccion;

    @Column(length = 255)
    private String referencias;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol = Rol.CLIENTE;

    private LocalDateTime fechaRegistro = LocalDateTime.now();

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Usuario() {}

    /** Devuelve el valor de id. */
    public Long getId() { return id; }
    /** Asigna el valor de id. */
    public void setId(Long id) { this.id = id; }

    /** Devuelve el valor de rut. */
    public String getRut() { return rut; }
    /** Asigna el valor de rut. */
    public void setRut(String rut) { this.rut = rut; }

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

    /** Devuelve el valor de rol. */
    public Rol getRol() { return rol; }
    /** Asigna el valor de rol. */
    public void setRol(Rol rol) { this.rol = rol; }

    /** Devuelve el valor de fecha registro. */
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    /** Asigna el valor de fecha registro. */
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
