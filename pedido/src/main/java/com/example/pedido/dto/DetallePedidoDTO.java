/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.pedido.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class DetallePedidoDTO {

    @NotNull
    private Long productoId;

    @NotBlank
    private String nombreProducto;

    @NotBlank
    private String talla;

    @NotNull
    @Min(1)
    private Integer cantidad;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal precioUnitario;

    /** Devuelve el valor de producto id. */
    public Long getProductoId() { return productoId; }
    /** Asigna el valor de producto id. */
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    /** Devuelve el valor de nombre producto. */
    public String getNombreProducto() { return nombreProducto; }
    /** Asigna el valor de nombre producto. */
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    /** Devuelve el valor de talla. */
    public String getTalla() { return talla; }
    /** Asigna el valor de talla. */
    public void setTalla(String talla) { this.talla = talla; }

    /** Devuelve el valor de cantidad. */
    public Integer getCantidad() { return cantidad; }
    /** Asigna el valor de cantidad. */
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    /** Devuelve el valor de precio unitario. */
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    /** Asigna el valor de precio unitario. */
    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}
