/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.tiendazapatillas.productos.service;

import com.tiendazapatillas.productos.model.Suscripcion;
import com.tiendazapatillas.productos.repository.SuscripcionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class SuscripcionService {

    private final SuscripcionRepository repository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public SuscripcionService(SuscripcionRepository repository) {
        this.repository = repository;
    }

    /** Registra el correo para recibir novedades de la tienda. */
    @Transactional
    public Suscripcion suscribir(String correo) {

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                "El correo es obligatorio"
            );
        }

        String correoNormalizado = correo.trim().toLowerCase();

        if (repository.existsByCorreo(correoNormalizado)) {
            throw new IllegalArgumentException(
                "El correo ya está suscrito a las promociones"
            );
        }

        Suscripcion suscripcion = new Suscripcion();
        suscripcion.setCorreo(correoNormalizado);

        return repository.save(suscripcion);
    }
}
