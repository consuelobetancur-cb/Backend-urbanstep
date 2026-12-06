/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.pedido.repository;

import com.example.pedido.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
}

