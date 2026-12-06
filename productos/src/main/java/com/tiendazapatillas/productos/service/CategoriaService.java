/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.tiendazapatillas.productos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.tiendazapatillas.productos.model.Categoria;
import com.tiendazapatillas.productos.repository.CategoriaRepository;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    /** Consulta todos los registros disponibles. */
    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    /** Busca el registro correspondiente al identificador recibido. */
    public Optional<Categoria> obtenerPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    /** Guarda el registro con los datos recibidos. */
    public Categoria guardar(Categoria categoria) {
        // Validación para evitar duplicados y prevenir el error 500
        if (categoriaRepository.existsByNombre(categoria.getNombre())) {
            throw new IllegalArgumentException("La categoría '" + categoria.getNombre() + "' ya existe.");
        }
        return categoriaRepository.save(categoria);
    }
    
    /** Elimina el elemento indicado. */
    public void eliminar(Long id) {
        categoriaRepository.deleteById(id);
    }
}
