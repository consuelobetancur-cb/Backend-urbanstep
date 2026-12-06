/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */

package com.tiendazapatillas.productos.repository;

import com.tiendazapatillas.productos.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface InventarioRepository
        extends JpaRepository<Inventario, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Inventario> findByZapatillaIdAndTallaAndSucursal(
            Long zapatillaId,
            String talla,
            String sucursal
    );

    /** Busca registros según los criterios definidos por la consulta. */
    List<Inventario> findByZapatillaId(Long zapatillaId);

    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByZapatillaId(Long zapatillaId);

    /** Elimina los registros asociados a la zapatilla indicada. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Inventario i WHERE i.zapatillaId = :zapatillaId")
    int eliminarPorZapatillaId(@Param("zapatillaId") Long zapatillaId);

    /** Busca registros según los criterios definidos por la consulta. */
    @Query("""
        SELECT i FROM Inventario i
        WHERE i.cantidadDisponible <= i.umbralMinimo
        """)
    List<Inventario> findInventarioCritico();
}
