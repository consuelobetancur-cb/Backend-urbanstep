/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.reportes.repository;

import com.example.reportes.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface ReporteRepository extends JpaRepository<Reporte, Long> {
}
