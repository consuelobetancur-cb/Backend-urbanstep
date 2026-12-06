/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.usuarios.service;

import com.example.usuarios.dto.FavoritoDTO;
import com.example.usuarios.exception.FavoritoNoEncontradoException;
import com.example.usuarios.exception.RecursoDuplicadoException;
import com.example.usuarios.exception.UsuarioNoEncontradoException;
import com.example.usuarios.model.Favorito;
import com.example.usuarios.model.Usuario;
import com.example.usuarios.repository.FavoritoRepository;
import com.example.usuarios.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final UsuarioRepository usuarioRepository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public FavoritoService(
            FavoritoRepository favoritoRepository,
            UsuarioRepository usuarioRepository) {
        this.favoritoRepository = favoritoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** Añade el elemento indicado con los datos recibidos. */
    @Transactional
    public Map<String, Object> agregar(Long usuarioId, FavoritoDTO dto) {

        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException(
                "El ID del usuario debe ser positivo"
            );
        }

        if (dto.getProductoId() == null || dto.getProductoId() <= 0) {
            throw new IllegalArgumentException(
                "El ID del producto debe ser positivo"
            );
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new UsuarioNoEncontradoException(
                "No existe el usuario con ID " + usuarioId
            ));

        Long productoId = dto.getProductoId();

        if (favoritoRepository.existsByUsuario_IdAndProductoId(
                usuarioId, productoId)) {
            throw new RecursoDuplicadoException(
                "Este producto ya está en favoritos"
            );
        }

        Favorito favorito = new Favorito(usuario, productoId);
        Favorito guardado = favoritoRepository.save(favorito);

        return Map.of(
            "mensaje", "Producto agregado a favoritos",
            "idFavorito", guardado.getId(),
            "usuarioId", usuarioId,
            "productoId", productoId
        );
    }

    /** Consulta la colección de registros disponible. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listar(Long usuarioId) {

        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException(
                "El ID del usuario debe ser positivo"
            );
        }

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new UsuarioNoEncontradoException(
                "No existe el usuario con ID " + usuarioId
            );
        }

        return favoritoRepository.findByUsuario_Id(usuarioId)
            .stream()
            .map(favorito -> Map.<String, Object>of(
                "id", favorito.getId(),
                "usuarioId", usuarioId,
                "productoId", favorito.getProductoId()
            ))
            .toList();
    }

    /** Elimina el elemento indicado. */
    @Transactional
    public Map<String, Object> eliminar(Long usuarioId, Long productoId) {

        if (usuarioId == null || usuarioId <= 0
                || productoId == null || productoId <= 0) {
            throw new IllegalArgumentException(
                "Los IDs de usuario y producto deben ser positivos"
            );
        }

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new UsuarioNoEncontradoException(
                "No existe el usuario con ID " + usuarioId
            );
        }

        Favorito favorito = favoritoRepository
            .findByUsuario_IdAndProductoId(usuarioId, productoId)
            .orElseThrow(() -> new FavoritoNoEncontradoException(
                "El producto no está en los favoritos de este usuario"
            ));

        favoritoRepository.delete(favorito);

        return Map.of(
            "mensaje", "Producto eliminado de favoritos",
            "usuarioId", usuarioId,
            "productoId", productoId
        );
    }
}
