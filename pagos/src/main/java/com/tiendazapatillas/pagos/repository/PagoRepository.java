/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.tiendazapatillas.pagos.repository;

import com.tiendazapatillas.pagos.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface PagoRepository extends JpaRepository<Pago, Long> {
    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Pago> findByPedidoId(Long pedidoId);
    
    // Para que el cliente vea sus pagos anteriores
    /** Busca registros según los criterios definidos por la consulta. */
    List<Pago> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
    
    // Para que el administrador revise pagos por estado
    /** Busca registros según los criterios definidos por la consulta. */
    List<Pago> findByEstadoOrderByFechaCreacionDesc(String estado);
}
