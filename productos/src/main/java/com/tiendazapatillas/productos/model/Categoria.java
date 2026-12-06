/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Column(nullable = false, length = 100, unique = true)
    private String nombre;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Categoria() {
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
}
