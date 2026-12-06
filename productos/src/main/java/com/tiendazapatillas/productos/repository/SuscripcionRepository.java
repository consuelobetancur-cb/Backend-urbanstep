/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */

package com.tiendazapatillas.productos.repository;

import com.tiendazapatillas.productos.model.Suscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface SuscripcionRepository
        extends JpaRepository<Suscripcion, Long> {

    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByCorreo(String correo);
}
