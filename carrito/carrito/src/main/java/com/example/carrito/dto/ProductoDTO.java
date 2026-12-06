/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.example.carrito.dto;

import java.math.BigDecimal;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ProductoDTO {

    private Long id;
    private String nombre;
    private String marca;
    private BigDecimal precio;
    private Integer stock;
    private String imagenUrl;
    private String talla;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ProductoDTO() {
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de nombre. */
    public String getNombre() {
        return nombre;
    }

    /** Asigna el valor de nombre. */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** Devuelve el valor de marca. */
    public String getMarca() {
        return marca;
    }

    /** Asigna el valor de marca. */
    public void setMarca(String marca) {
        this.marca = marca;
    }

    /** Devuelve el valor de precio. */
    public BigDecimal getPrecio() {
        return precio;
    }

    /** Asigna el valor de precio. */
    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    /** Devuelve el valor de stock. */
    public Integer getStock() {
        return stock;
    }

    /** Asigna el valor de stock. */
    public void setStock(Integer stock) {
        this.stock = stock;
    }

    /** Devuelve el valor de imagen url. */
    public String getImagenUrl() {
        return imagenUrl;
    }

    /** Asigna el valor de imagen url. */
    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    /** Devuelve el valor de talla. */
    public String getTalla() {
        return talla;
    }

    /** Asigna el valor de talla. */
    public void setTalla(String talla) {
        this.talla = talla;
    }
}
