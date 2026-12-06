/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.resenas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(
    name = "resenas",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"pedido_id", "zapatilla_id", "usuario_id"}
    )
)
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @NotNull(message = "El ID de la zapatilla es obligatorio")
    @Column(name = "zapatilla_id", nullable = false)
    private Long zapatillaId;

    @NotNull(message = "El ID del usuario es obligatorio")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @NotNull
    @Min(1)
    @Max(5)
    @Column(nullable = false)
    private Integer puntuacion;

    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String comentario;

    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    /** Devuelve el valor de id. */
    public Long getId() { return id; }
    /** Asigna el valor de id. */
    public void setId(Long id) { this.id = id; }

    /** Devuelve el valor de pedido id. */
    public Long getPedidoId() { return pedidoId; }
    /** Asigna el valor de pedido id. */
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }

    /** Devuelve el valor de zapatilla id. */
    public Long getZapatillaId() { return zapatillaId; }
    /** Asigna el valor de zapatilla id. */
    public void setZapatillaId(Long zapatillaId) { this.zapatillaId = zapatillaId; }

    /** Devuelve el valor de usuario id. */
    public Long getUsuarioId() { return usuarioId; }
    /** Asigna el valor de usuario id. */
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    /** Devuelve el valor de puntuacion. */
    public Integer getPuntuacion() { return puntuacion; }
    /** Asigna el valor de puntuacion. */
    public void setPuntuacion(Integer puntuacion) { this.puntuacion = puntuacion; }

    /** Devuelve el valor de comentario. */
    public String getComentario() { return comentario; }
    /** Asigna el valor de comentario. */
    public void setComentario(String comentario) { this.comentario = comentario; }

    /** Devuelve el valor de estado. */
    public String getEstado() { return estado; }
    /** Asigna el valor de estado. */
    public void setEstado(String estado) { this.estado = estado; }

    /** Devuelve el valor de fecha creacion. */
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    /** Asigna el valor de fecha creacion. */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
