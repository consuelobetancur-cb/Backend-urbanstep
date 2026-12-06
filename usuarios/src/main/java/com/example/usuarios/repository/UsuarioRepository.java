/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
package com.example.usuarios.repository;

import com.example.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Declara consultas a la base de datos; Spring implementa las operaciones del repositorio. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Usuario> findByCorreo(String correo);

    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByCorreo(String correo);
    
    /** Comprueba si existen registros según los criterios definidos por la consulta. */
    boolean existsByRut(String rut);

    /** Busca registros según los criterios definidos por la consulta. */
    Optional<Usuario> findByRut(String rut);
}
