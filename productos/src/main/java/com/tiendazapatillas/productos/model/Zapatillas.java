/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.productos.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "zapatillas")
public class Zapatillas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la zapatilla es obligatorio")
    @Column(nullable = false, length = 200)
    private String nombre;

    @NotBlank(message = "La marca es obligatoria")
    @Column(nullable = false, length = 100)
    private String marca;

    @Column(length = 50)
    private String color;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "El precio debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private Integer stock;

    @NotBlank(message = "La imagen es obligatoria")
    @Column(nullable = false, length = 500)
    private String imagenUrl;

    @NotBlank(message = "La talla es obligatoria")
    @Column(nullable = false, length = 20)
    private String talla;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
private boolean destacado = false;

/** Indica el valor de destacado. */
public boolean isDestacado() {
    return destacado;
}

/** Asigna el valor de destacado. */
public void setDestacado(boolean destacado) {
    this.destacado = destacado;
} 
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Zapatillas() {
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

    /** Devuelve el valor de color. */
    public String getColor() {
        return color;
    }

    /** Asigna el valor de color. */
    public void setColor(String color) {
        this.color = color;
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

    /** Devuelve el valor de categoria. */
    public Categoria getCategoria() {
        return categoria;
    }

    /** Asigna el valor de categoria. */
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
