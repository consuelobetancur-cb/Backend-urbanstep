/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.soporte.model.SolicitudSoporte;

import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface SolicitudSoporteRepository
        extends JpaRepository<SolicitudSoporte, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<SolicitudSoporte> findByClienteId(Long clienteId);

    /** Incluye tickets propios y consultas antiguas sin cliente cuyo correo corresponde a la sesión. */
    List<SolicitudSoporte> findByClienteIdOrClienteIdIsNullAndCorreoIgnoreCase(Long clienteId, String correo);
}
