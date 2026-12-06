/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.tiendazapatillas.productos.service;

import com.tiendazapatillas.productos.model.Promocion;
import com.tiendazapatillas.productos.repository.PromocionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class PromocionService {

    private final PromocionRepository repository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PromocionService(PromocionRepository repository) {
        this.repository = repository;
    }

    /** Valida y registra una nueva promoción. */
    @Transactional
    public Promocion crearPromocion(Promocion promocion) {

        promocion.setCodigo(
            promocion.getCodigo().trim().toUpperCase()
        );

        if (promocion.getFechaFin().isBefore(
                promocion.getFechaInicio())) {
            throw new IllegalArgumentException(
                "La fecha de fin no puede ser anterior a la fecha de inicio"
            );
        }

        if (repository.findByCodigo(promocion.getCodigo()).isPresent()) {
            throw new IllegalArgumentException(
                "Ya existe una promoción con ese código"
            );
        }

        if (promocion.getActivo() == null) {
            promocion.setActivo(true);
        }

        return repository.save(promocion);
    }

    /** Consulta las promociones habilitadas para su uso. */
    public List<Promocion> obtenerPromocionesActivas() {
        LocalDate hoy = LocalDate.now();

        return repository
            .findByActivoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                hoy, hoy
            );
    }

    /** Comprueba que el cupón exista y pueda utilizarse. */
    public Promocion validarCupon(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                "El código del cupón es obligatorio"
            );
        }

        Promocion promocion = repository
            .findByCodigo(codigo.trim().toUpperCase())
            .orElseThrow(() ->
                new IllegalArgumentException("Cupón no encontrado")
            );

        LocalDate hoy = LocalDate.now();

        if (!Boolean.TRUE.equals(promocion.getActivo())) {
            throw new IllegalArgumentException(
                "El cupón ha sido desactivado"
            );
        }

        if (hoy.isBefore(promocion.getFechaInicio())
                || hoy.isAfter(promocion.getFechaFin())) {
            throw new IllegalArgumentException(
                "El cupón está fuera de su periodo de validez"
            );
        }

        return promocion;
    }

    /** Deshabilita la promoción indicada. */
    @Transactional
    public void desactivarPromocion(Long id) {

        Promocion promocion = repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Promoción no encontrada")
            );

        promocion.setActivo(false);
        repository.save(promocion);
    }
}
