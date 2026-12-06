/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.reportes.model;


import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity 
@Table (name = "reportes")
public class Reporte {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;
    private LocalDateTime fechaGeneracion;
    private String generadoPor;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Reporte() {
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Devuelve el valor de tipo. */
    public String getTipo() {
        return tipo;
    }

    /** Asigna el valor de tipo. */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /** Devuelve el valor de fecha generacion. */
    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    /** Asigna el valor de fecha generacion. */
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    /** Devuelve el valor de generado por. */
    public String getGeneradoPor() {
        return generadoPor;
    }

    /** Asigna el valor de generado por. */
    public void setGeneradoPor(String generadoPor) {
        this.generadoPor = generadoPor;
    }
}
