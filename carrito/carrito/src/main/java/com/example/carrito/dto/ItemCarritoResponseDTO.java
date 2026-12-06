/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.example.carrito.dto;

import java.math.BigDecimal;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ItemCarritoResponseDTO {

    private Long id;
    private Long productoId;
    private String nombreProducto;
    private String talla;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ItemCarritoResponseDTO() {
    }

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

    /** Devuelve el valor de subtotal. */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /** Asigna el valor de subtotal. */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
