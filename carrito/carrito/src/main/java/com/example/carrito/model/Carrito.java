/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.example.carrito.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "carritos")
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long clienteId;

    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaActualizacion;

    @OneToMany(
        mappedBy = "carrito",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<ItemCarrito> items = new ArrayList<>();

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Carrito() {
    }

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Carrito(Long id, Long clienteId,
                   LocalDateTime fechaCreacion,
                   LocalDateTime fechaActualizacion,
                   List<ItemCarrito> items) {
        this.id = id;
        this.clienteId = clienteId;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.items = items;
    }

    /** Inicializa los datos automáticos antes de guardar un registro nuevo. */
    @PrePersist
    public void antesDeGuardar() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    /** Actualiza los datos automáticos antes de guardar los cambios. */
    @PreUpdate
    public void antesDeActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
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

    /** Asigna el valor de fecha creacion. */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /** Devuelve el valor de fecha actualizacion. */
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    /** Asigna el valor de fecha actualizacion. */
    public void setFechaActualizacion(
            LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    /** Devuelve el valor de items. */
    public List<ItemCarrito> getItems() {
        return items;
    }

    /** Asigna el valor de items. */
    public void setItems(List<ItemCarrito> items) {
        this.items = items;
    }
}
