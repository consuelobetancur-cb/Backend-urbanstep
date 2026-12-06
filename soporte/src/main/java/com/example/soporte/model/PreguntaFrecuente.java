/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.soporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "pregunta_frecuente")
public class PreguntaFrecuente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 300)
    private String pregunta;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String respuesta;

    @Column(length = 100)
    private String categoria;

    @Column(nullable = false)
    private boolean activa = true;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PreguntaFrecuente() {
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de pregunta. */
    public String getPregunta() {
        return pregunta;
    }

    /** Asigna el valor de pregunta. */
    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    /** Devuelve el valor de respuesta. */
    public String getRespuesta() {
        return respuesta;
    }

    /** Asigna el valor de respuesta. */
    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    /** Devuelve el valor de categoria. */
    public String getCategoria() {
        return categoria;
    }

    /** Asigna el valor de categoria. */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    /** Indica el valor de activa. */
    public boolean isActiva() {
        return activa;
    }

    /** Asigna el valor de activa. */
    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
