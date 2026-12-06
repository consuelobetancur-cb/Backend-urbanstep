/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.carrito.repository;

import com.example.carrito.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface ItemCarritoRepository
        extends JpaRepository<ItemCarrito, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<ItemCarrito> findByCarritoId(Long carritoId);

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<ItemCarrito> findByIdAndCarritoId(
        Long id, Long carritoId
    );
}
