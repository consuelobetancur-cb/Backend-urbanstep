/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.pedido.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pedido.enums.EstadoPedido;
import com.example.pedido.model.Pedido;

import java.time.LocalDateTime;
import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<Pedido> findByClienteIdOrderByFechaCreacionDesc(Long clienteId);

    /** Busca registros según los criterios definidos por la consulta. */
    List<Pedido> findByEstado(EstadoPedido estado);

    /** Busca registros según los criterios definidos por la consulta. */
    List<Pedido> findByClienteId(Long clienteId);

    /** Busca registros según los criterios definidos por la consulta. */
    List<Pedido> findByFechaCreacionBetween(
        LocalDateTime desde,
        LocalDateTime hasta
    );
}
