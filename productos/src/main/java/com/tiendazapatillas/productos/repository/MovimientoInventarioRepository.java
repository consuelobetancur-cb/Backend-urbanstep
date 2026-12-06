/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.tiendazapatillas.productos.repository;

import com.tiendazapatillas.productos.model.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface MovimientoInventarioRepository
        extends JpaRepository<MovimientoInventario, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<MovimientoInventario>
        findByInventarioIdOrderByFechaMovimientoDesc(Long inventarioId);

    /** Elimina los registros asociados a la zapatilla indicada. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM MovimientoInventario m WHERE m.inventario.id IN "
            + "(SELECT i.id FROM Inventario i WHERE i.zapatillaId = :zapatillaId)")
    int eliminarPorZapatillaId(@Param("zapatillaId") Long zapatillaId);
}
