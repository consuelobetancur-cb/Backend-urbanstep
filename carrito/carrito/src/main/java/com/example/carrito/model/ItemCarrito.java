/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.carrito.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "items_carrito")
public class ItemCarrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private String nombreProducto;

    @Column(nullable = false)
    private String talla;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrito_id", nullable = false)
    private Carrito carrito;

    // Constructor vacío requerido por JPA
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ItemCarrito() {
    }

    // Getters y setters
    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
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

    /** Devuelve el valor de carrito. */
    public Carrito getCarrito() {
        return carrito;
    }

    /** Asigna el valor de carrito. */
    public void setCarrito(Carrito carrito) {
        this.carrito = carrito;
    }
}
