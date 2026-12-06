/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.pedido.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.pedido.enums.EstadoPostventa;
import com.example.pedido.model.SolicitudPostventa;

import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface SolicitudPostventaRepository
        extends JpaRepository<SolicitudPostventa, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<SolicitudPostventa>
        findByClienteIdOrderByFechaSolicitudDesc(Long clienteId);

    /** Busca registros según los criterios definidos por la consulta. */
    List<SolicitudPostventa> findByEstado(EstadoPostventa estado);
}
