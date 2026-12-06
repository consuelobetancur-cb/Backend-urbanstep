/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.productos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "promociones")
public class Promocion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El código es obligatorio")
    @Column(unique = true, nullable = false, length = 50)
    private String codigo;

    @NotBlank(message = "La descripción es obligatoria")
    @Column(nullable = false)
    private String descripcion;

    @NotNull(message = "El porcentaje de descuento es obligatorio")
    @Min(value = 1, message = "El descuento debe ser mínimo 1%")
    @Max(value = 100, message = "El descuento no puede superar el 100%")
    @Column(nullable = false)
    private Integer porcentajeDescuento;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaFin;

    @Column(nullable = false)
    private Boolean activo = true;

    /** Comprueba que el inicio de la promoción no sea posterior a su fin. */
    @AssertTrue(message =
        "La fecha de fin no puede ser anterior a la fecha de inicio")
    public boolean isRangoFechasValido() {
        if (fechaInicio == null || fechaFin == null) {
            return true;
        }
        return !fechaFin.isBefore(fechaInicio);
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de codigo. */
    public String getCodigo() {
        return codigo;
    }

    /** Asigna el valor de codigo. */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /** Devuelve el valor de descripcion. */
    public String getDescripcion() {
        return descripcion;
    }

    /** Asigna el valor de descripcion. */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Devuelve el valor de porcentaje descuento. */
    public Integer getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    /** Asigna el valor de porcentaje descuento. */
    public void setPorcentajeDescuento(Integer porcentajeDescuento) {
        this.porcentajeDescuento = porcentajeDescuento;
    }

    /** Devuelve el valor de fecha inicio. */
    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    /** Asigna el valor de fecha inicio. */
    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /** Devuelve el valor de fecha fin. */
    public LocalDate getFechaFin() {
        return fechaFin;
    }

    /** Asigna el valor de fecha fin. */
    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    /** Devuelve el valor de activo. */
    public Boolean getActivo() {
        return activo;
    }

    /** Asigna el valor de activo. */
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
