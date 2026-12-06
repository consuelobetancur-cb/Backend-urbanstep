/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.soporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "solicitud_soporte")
public class SolicitudSoporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long clienteId;

    @NotBlank
    @Column(nullable = false)
    private String nombre;

    @NotBlank
    @Email
    @Column(nullable = false)
    private String correo;

    @NotBlank
    @Column(nullable = false)
    private String asunto;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    @Column(nullable = false)
    private String categoria = "General";

    @Column(nullable = false)
    private String estado = "PENDIENTE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaActualizacion;

    /** Inicializa los datos automáticos antes de guardar un registro nuevo. */
    @PrePersist
    public void antesDeGuardar() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = fechaCreacion;
    }

    /** Actualiza los datos automáticos antes de guardar los cambios. */
    @PreUpdate
    public void antesDeActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public SolicitudSoporte() {}

    /** Devuelve el valor de id. */
    public Long getId() { return id; }
    /** Asigna el valor de id. */
    public void setId(Long id) { this.id = id; }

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

    /** Devuelve el valor de estado. */
    public String getEstado() { return estado; }
    /** Asigna el valor de estado. */
    public void setEstado(String estado) { this.estado = estado; }

    /** Devuelve el valor de fecha creacion. */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /** Devuelve el valor de fecha actualizacion. */
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
}
