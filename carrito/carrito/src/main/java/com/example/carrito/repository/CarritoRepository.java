/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.carrito.repository;


import com.example.carrito.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface CarritoRepository
        extends JpaRepository<Carrito, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Carrito> findByClienteId(Long clienteId);
}
