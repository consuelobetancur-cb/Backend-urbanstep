/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.tiendazapatillas.productos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tiendazapatillas.productos.model.Zapatillas;
import com.tiendazapatillas.productos.repository.ZapatillaRepository;
import com.tiendazapatillas.productos.repository.InventarioRepository;
import com.tiendazapatillas.productos.repository.MovimientoInventarioRepository;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class ZapatillaService {

    private final ZapatillaRepository zapatillaRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ZapatillaService(ZapatillaRepository zapatillaRepository,
                            InventarioRepository inventarioRepository,
                            MovimientoInventarioRepository movimientoRepository) {
        this.zapatillaRepository = zapatillaRepository;
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
    }

    // Obtener todas las zapatillas
    /** Consulta todos los registros disponibles. */
    public List<Zapatillas> obtenerTodas() {
        return zapatillaRepository.findAll();
    }

    // Obtener una zapatilla por ID
    /** Busca el registro correspondiente al identificador recibido. */
    public Optional<Zapatillas> obtenerPorId(Long id) {
        return zapatillaRepository.findById(id);
    }

    // Buscar zapatillas utilizando filtros
    /** Busca zapatillas según los criterios recibidos. */
    public List<Zapatillas> buscarConFiltros(
            String nombre,
            String marca,
            String talla,
            String color,
            java.math.BigDecimal precioMin,
            java.math.BigDecimal precioMax) {

        return zapatillaRepository.buscarConFiltros(
                nombre,
                marca,
                talla,
                color,
                precioMin,
                precioMax
        );
    }

    // CREAR ZAPATILLA
    /** Guarda el registro con los datos recibidos. */
    public Zapatillas guardar(Zapatillas zapatilla) {

        // Evitar zapatillas duplicadas por nombre y marca
        if (zapatillaRepository.existsByNombreAndMarca(
                zapatilla.getNombre(),
                zapatilla.getMarca())) {

            throw new IllegalArgumentException(
                    "La zapatilla '" +
                    zapatilla.getNombre() +
                    "' de la marca '" +
                    zapatilla.getMarca() +
                    "' ya existe."
            );
        }

        return zapatillaRepository.save(zapatilla);
    }

    // EDITAR ZAPATILLA
    /** Guarda los cambios del elemento indicado. */
    public Zapatillas actualizar(Long id, Zapatillas zapatilla) {

        // 1. Buscar la zapatilla existente
        Zapatillas existente = zapatillaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No existe una zapatilla con ID: " + id
                        )
                );

        // 2. Comprobar si existe otra zapatilla con el mismo nombre y marca
        Optional<Zapatillas> duplicada =
                zapatillaRepository.findByNombreAndMarca(
                        zapatilla.getNombre(),
                        zapatilla.getMarca()
                );

        // 3. Evitar duplicados, excepto si es la misma zapatilla
        if (duplicada.isPresent()
                && !duplicada.get().getId().equals(id)) {

            throw new IllegalArgumentException(
                    "La zapatilla '" +
                    zapatilla.getNombre() +
                    "' de la marca '" +
                    zapatilla.getMarca() +
                    "' ya existe."
            );
        }

        // 4. Actualizar los datos
        existente.setNombre(zapatilla.getNombre());
        existente.setMarca(zapatilla.getMarca());
        existente.setColor(zapatilla.getColor());
        existente.setTalla(zapatilla.getTalla());
        existente.setPrecio(zapatilla.getPrecio());
        existente.setImagenUrl(zapatilla.getImagenUrl());
        existente.setCategoria(zapatilla.getCategoria());

        // 5. Actualizar si aparece o no en el Home
        existente.setDestacado(zapatilla.isDestacado());

        // 6. Guardar los cambios en la base de datos
        return zapatillaRepository.save(existente);
    }

    /** Comprueba si la zapatilla tiene registros de existencias. */
    public boolean tieneInventario(Long id) {
        return inventarioRepository.existsByZapatillaId(id);
    }

    // Eliminar primero las dependencias, sin dejar tallas o movimientos huérfanos.
    // La transacción deshace todos los cambios si alguno de los borrados falla.
    /** Elimina el elemento indicado. */
    @Transactional
    public void eliminar(Long id) {
        movimientoRepository.eliminarPorZapatillaId(id);
        inventarioRepository.eliminarPorZapatillaId(id);
        zapatillaRepository.deleteById(id);
    }
}
