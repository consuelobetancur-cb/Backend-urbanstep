/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.soporte.model.RespuestaSoporte;

import java.util.List;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface RespuestaSoporteRepository
        extends JpaRepository<RespuestaSoporte, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<RespuestaSoporte> findBySolicitudId(Long solicitudId);
}
