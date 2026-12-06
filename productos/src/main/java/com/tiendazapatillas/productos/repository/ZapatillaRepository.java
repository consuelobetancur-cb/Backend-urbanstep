/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.tiendazapatillas.productos.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tiendazapatillas.productos.model.Zapatillas;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
@Repository
public interface ZapatillaRepository extends JpaRepository<Zapatillas, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<Zapatillas> findByCategoriaId(Long categoriaId);

    // Comprueba si ya existe una zapatilla con el mismo nombre y marca
    // Se utiliza principalmente al CREAR una zapatilla.
    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByNombreAndMarca(String nombre, String marca);

    // Busca una zapatilla específica por nombre y marca.
    // Se utiliza al EDITAR para comprobar si el duplicado pertenece
    // a otra zapatilla.
    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Zapatillas> findByNombreAndMarca(String nombre, String marca);

    // Consulta para filtros combinados u opcionales
    /** Busca zapatillas según los criterios recibidos. */
    @Query("SELECT z FROM Zapatillas z WHERE " +
           "(:nombre IS NULL OR LOWER(z.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
           "(:marca IS NULL OR LOWER(z.marca) = LOWER(:marca)) AND " +
           "(:talla IS NULL OR LOWER(z.talla) = LOWER(:talla)) AND " +
           "(:color IS NULL OR LOWER(z.color) = LOWER(:color)) AND " +
           "(:precioMin IS NULL OR z.precio >= :precioMin) AND " +
           "(:precioMax IS NULL OR z.precio <= :precioMax)")
    List<Zapatillas> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("marca") String marca,
            @Param("talla") String talla,
            @Param("color") String color,
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax);
}
