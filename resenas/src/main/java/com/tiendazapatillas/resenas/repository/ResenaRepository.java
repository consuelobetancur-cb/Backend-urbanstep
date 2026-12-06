/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */

package com.tiendazapatillas.resenas.repository;

import com.tiendazapatillas.resenas.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface ResenaRepository extends JpaRepository<Resena, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<Resena> findByZapatillaIdAndEstadoOrderByFechaCreacionDesc(
        Long zapatillaId, String estado
    );

    /** Busca registros según los criterios definidos por la consulta. */
    List<Resena> findByZapatillaIdAndEstadoAndPuntuacionOrderByFechaCreacionDesc(
        Long zapatillaId, String estado, Integer puntuacion
    );

    /** Busca registros según los criterios definidos por la consulta. */
    List<Resena> findByEstadoOrderByFechaCreacionAsc(String estado);

    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByPedidoIdAndZapatillaIdAndUsuarioId(
        Long pedidoId, Long zapatillaId, Long usuarioId
    );
}
