/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
package com.example.carrito.dto;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ItemCarritoRequestDTO {

    private Long productoId;
    private String talla;
    private Integer cantidad;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ItemCarritoRequestDTO() {
    }

    /** Devuelve el valor de producto id. */
    public Long getProductoId() {
        return productoId;
    }

    /** Asigna el valor de producto id. */
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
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
}
