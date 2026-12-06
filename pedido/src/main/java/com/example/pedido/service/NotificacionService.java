/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.pedido.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class NotificacionService {

    private static final Logger log =
            LoggerFactory.getLogger(NotificacionService.class);

    /** Prepara la notificación correspondiente al cambio del pedido. */
    public void notificar(Long clienteId, String mensaje) {
        log.info(
            "NOTIFICACION para cliente {}: {}",
            clienteId,
            mensaje
        );
    }
}
