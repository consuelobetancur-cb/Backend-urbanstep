/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.productos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "suscripciones")
public class Suscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ser un correo válido")
    @Column(unique = true, nullable = false)
    private String correo;

    @Column(nullable = false)
    private LocalDateTime fechaSuscripcion = LocalDateTime.now();

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de correo. */
    public String getCorreo() {
        return correo;
    }

    /** Asigna el valor de correo. */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** Devuelve el valor de fecha suscripcion. */
    public LocalDateTime getFechaSuscripcion() {
        return fechaSuscripcion;
    }

    /** Asigna el valor de fecha suscripcion. */
    public void setFechaSuscripcion(LocalDateTime fechaSuscripcion) {
        this.fechaSuscripcion = fechaSuscripcion;
    }
}
