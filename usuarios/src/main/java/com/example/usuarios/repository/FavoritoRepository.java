/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.usuarios.repository;

import com.example.usuarios.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    List<Favorito> findByUsuario_Id(Long usuarioId);

    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByUsuario_IdAndProductoId(
        Long usuarioId,
        Long productoId
    );

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Favorito> findByUsuario_IdAndProductoId(
        Long usuarioId,
        Long productoId
    );
}
