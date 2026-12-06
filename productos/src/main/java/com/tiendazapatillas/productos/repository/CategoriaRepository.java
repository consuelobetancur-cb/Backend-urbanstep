/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.tiendazapatillas.productos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tiendazapatillas.productos.model.Categoria;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
@Repository 
public interface  CategoriaRepository extends JpaRepository<Categoria,Long> {
    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByNombre(String nombre);
}

