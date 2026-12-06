/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.tiendazapatillas.pagos.repository;

import com.tiendazapatillas.pagos.model.PagoProducto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface PagoProductoRepository
        extends JpaRepository<PagoProducto, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<PagoProducto> findByPagoId(Long pagoId);
}
