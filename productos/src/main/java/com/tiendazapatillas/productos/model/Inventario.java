/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.productos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(
    name = "inventario",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"zapatilla_id", "talla", "sucursal"}
    )
)
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID de la zapatilla es obligatorio")
    @Column(name = "zapatilla_id", nullable = false)
    private Long zapatillaId;

    @NotBlank(message = "La talla es obligatoria y no puede estar vacía")
    @Column(nullable = false)
    private String talla;

    @NotBlank(message = "La sucursal es obligatoria y no puede estar vacía")
    @Column(nullable = false)
    private String sucursal = "Bodega Central";

    @NotNull(message = "La cantidad de stock es obligatoria")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private Integer cantidadDisponible;

    @NotNull(message = "El umbral mínimo es obligatorio")
    @Min(value = 0, message = "El umbral mínimo no puede ser negativo")
    @Column(nullable = false)
    private Integer umbralMinimo = 3;

    private LocalDateTime ultimaActualizacion = LocalDateTime.now();

    /** Registra la fecha de modificación del inventario. */
    @PrePersist
    @PreUpdate
    public void actualizarFecha() {
        ultimaActualizacion = LocalDateTime.now();
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de zapatilla id. */
    public Long getZapatillaId() {
        return zapatillaId;
    }

    /** Asigna el valor de zapatilla id. */
    public void setZapatillaId(Long zapatillaId) {
        this.zapatillaId = zapatillaId;
    }

    /** Devuelve el valor de talla. */
    public String getTalla() {
        return talla;
    }

    /** Asigna el valor de talla. */
    public void setTalla(String talla) {
        this.talla = talla;
    }

    /** Devuelve el valor de sucursal. */
    public String getSucursal() {
        return sucursal;
    }

    /** Asigna el valor de sucursal. */
    public void setSucursal(String sucursal) {
        this.sucursal = sucursal;
    }

    /** Devuelve el valor de cantidad disponible. */
    public Integer getCantidadDisponible() {
        return cantidadDisponible;
    }

    /** Asigna el valor de cantidad disponible. */
    public void setCantidadDisponible(Integer cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    /** Devuelve el valor de umbral minimo. */
    public Integer getUmbralMinimo() {
        return umbralMinimo;
    }

    /** Asigna el valor de umbral minimo. */
    public void setUmbralMinimo(Integer umbralMinimo) {
        this.umbralMinimo = umbralMinimo;
    }

    /** Devuelve el valor de ultima actualizacion. */
    public LocalDateTime getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    /** Asigna el valor de ultima actualizacion. */
    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }
}
