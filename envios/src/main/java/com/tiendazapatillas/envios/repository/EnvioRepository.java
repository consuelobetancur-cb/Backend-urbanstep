/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.tiendazapatillas.envios.repository;

import com.tiendazapatillas.envios.model.Envio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface EnvioRepository extends JpaRepository<Envio, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Envio> findByPedidoId(Long pedidoId);

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Envio> findByTrackingNumber(String trackingNumber);
}
