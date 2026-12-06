/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.soporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "respuesta_soporte")
public class RespuestaSoporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudSoporte solicitud;

    private Long administradorId;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    private LocalDateTime fechaRespuesta;

    /** Inicializa los datos automáticos antes de guardar un registro nuevo. */
    @PrePersist
    public void antesDeGuardar() {
        fechaRespuesta = LocalDateTime.now();
    }

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public RespuestaSoporte() {}

    /** Devuelve el valor de id. */
    public Long getId() { return id; }
    /** Asigna el valor de id. */
    public void setId(Long id) { this.id = id; }

    /** Devuelve el valor de solicitud. */
    public SolicitudSoporte getSolicitud() { return solicitud; }
    /** Asigna el valor de solicitud. */
    public void setSolicitud(SolicitudSoporte solicitud) {
        this.solicitud = solicitud;
    }

    /** Devuelve el valor de administrador id. */
    public Long getAdministradorId() { return administradorId; }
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

    /** Devuelve el valor de fecha respuesta. */
    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }
}
