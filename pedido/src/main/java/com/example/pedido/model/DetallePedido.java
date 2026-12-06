/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.example.pedido.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.math.BigDecimal;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "detalles_pedido")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    @JsonBackReference
    private Pedido pedido;

    @Column(nullable = false)
    private Long productoId;

    @Column(nullable = false, length = 150)
    private String nombreProducto;

    @Column(nullable = false, length = 10)
    private String talla;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Devuelve el valor de pedido. */
    public Pedido getPedido() {
        return pedido;
    }

    /** Asigna el valor de pedido. */
    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    /** Devuelve el valor de producto id. */
    public Long getProductoId() {
        return productoId;
    }

    /** Asigna el valor de producto id. */
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    /** Devuelve el valor de nombre producto. */
    public String getNombreProducto() {
        return nombreProducto;
    }

    /** Asigna el valor de nombre producto. */
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    /** Devuelve el valor de talla. */
    public String getTalla() {
        return talla;
    }

    /** Asigna el valor de talla. */
    public void setTalla(String talla) {
        this.talla = talla;
    }

    /** Devuelve el valor de cantidad. */
    public Integer getCantidad() {
        return cantidad;
    }

    /** Asigna el valor de cantidad. */
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    /** Devuelve el valor de precio unitario. */
    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    /** Asigna el valor de precio unitario. */
    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}
