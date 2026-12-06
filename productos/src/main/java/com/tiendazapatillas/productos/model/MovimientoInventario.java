/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.tiendazapatillas.productos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "inventario_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Inventario inventario;

    @Column(nullable = false, length = 50)
    private String tipoMovimiento;

    @Column(nullable = false)
    private Integer cantidad;

    private String observacion;

    private LocalDateTime fechaMovimiento = LocalDateTime.now();

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de inventario. */
    public Inventario getInventario() {
        return inventario;
    }

    /** Asigna el valor de inventario. */
    public void setInventario(Inventario inventario) {
        this.inventario = inventario;
    }

    /** Devuelve el valor de tipo movimiento. */
    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    /** Asigna el valor de tipo movimiento. */
    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    /** Devuelve el valor de cantidad. */
    public Integer getCantidad() {
        return cantidad;
    }

    /** Asigna el valor de cantidad. */
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    /** Devuelve el valor de observacion. */
    public String getObservacion() {
        return observacion;
    }

    /** Asigna el valor de observacion. */
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    /** Devuelve el valor de fecha movimiento. */
    public LocalDateTime getFechaMovimiento() {
        return fechaMovimiento;
    }

    /** Asigna el valor de fecha movimiento. */
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }
}
