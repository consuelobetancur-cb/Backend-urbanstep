/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.example.pedido.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.pedido.enums.EstadoPedido;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long clienteId;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costoEnvio = BigDecimal.ZERO;

    @OneToMany(
        mappedBy = "pedido",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    @JsonManagedReference
    private List<DetallePedido> detalles = new ArrayList<>();

    /** Añade el detalle y mantiene su relación con el pedido. */
    public void agregarDetalle(DetallePedido detalle) {
        detalles.add(detalle);
        detalle.setPedido(this);
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Devuelve el valor de cliente id. */
    public Long getClienteId() {
        return clienteId;
    }

    /** Asigna el valor de cliente id. */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /** Devuelve el valor de fecha creacion. */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /** Devuelve el valor de fecha entrega. */
    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    /** Asigna el valor de fecha entrega. */
    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    /** Devuelve el valor de estado. */
    public EstadoPedido getEstado() {
        return estado;
    }

    /** Asigna el valor de estado. */
    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    /** Devuelve el valor de total. */
    public BigDecimal getTotal() {
        return total;
    }

    /** Asigna el valor de total. */
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    /** Devuelve el valor de costo envio. */
    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }

    /** Asigna el valor de costo envio. */
    public void setCostoEnvio(BigDecimal costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    /** Devuelve el valor de detalles. */
    public List<DetallePedido> getDetalles() {
        return detalles;
    }
}
