/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.pedido.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.pedido.enums.EstadoPostventa;
import com.example.pedido.enums.TipoSolicitud;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "solicitudes_postventa")
public class SolicitudPostventa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long pedidoId;

    @Column(nullable = false)
    private Long clienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSolicitud tipo;

    @Column(nullable = false, length = 1000)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPostventa estado = EstadoPostventa.PENDIENTE;

    @Column(length = 1000)
    private String comentarioAdmin;

    @Column(nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "fotos_postventa",
        joinColumns = @JoinColumn(name = "solicitud_id")
    )
    @Column(name = "url_foto", length = 1000)
    private List<String> fotos = new ArrayList<>();

    /** Devuelve el valor de id. */
    public Long getId() { return id; }

    /** Devuelve el valor de pedido id. */
    public Long getPedidoId() { return pedidoId; }
    /** Asigna el valor de pedido id. */
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }

    /** Devuelve el valor de cliente id. */
    public Long getClienteId() { return clienteId; }
    /** Asigna el valor de cliente id. */
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    /** Devuelve el valor de tipo. */
    public TipoSolicitud getTipo() { return tipo; }
    /** Asigna el valor de tipo. */
    public void setTipo(TipoSolicitud tipo) { this.tipo = tipo; }

    /** Devuelve el valor de motivo. */
    public String getMotivo() { return motivo; }
    /** Asigna el valor de motivo. */
    public void setMotivo(String motivo) { this.motivo = motivo; }

    /** Devuelve el valor de estado. */
    public EstadoPostventa getEstado() { return estado; }
    /** Asigna el valor de estado. */
    public void setEstado(EstadoPostventa estado) { this.estado = estado; }

    /** Devuelve el valor de comentario admin. */
    public String getComentarioAdmin() { return comentarioAdmin; }
    /** Asigna el valor de comentario admin. */
    public void setComentarioAdmin(String comentarioAdmin) {
        this.comentarioAdmin = comentarioAdmin;
    }

    /** Devuelve el valor de fecha solicitud. */
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }

    /** Devuelve el valor de fotos. */
    public List<String> getFotos() { return fotos; }
    /** Asigna el valor de fotos. */
    public void setFotos(List<String> fotos) {
        this.fotos = fotos == null ? new ArrayList<>() : fotos;
    }
}
