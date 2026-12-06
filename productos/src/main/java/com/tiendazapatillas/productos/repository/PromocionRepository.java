/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */

package com.tiendazapatillas.productos.repository;

import com.tiendazapatillas.productos.model.Promocion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface PromocionRepository
        extends JpaRepository<Promocion, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Promocion> findByCodigo(String codigo);

    /** Busca registros según los criterios definidos por la consulta. */
    List<Promocion>
        findByActivoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            LocalDate fechaInicio,
            LocalDate fechaFin
        );
}
