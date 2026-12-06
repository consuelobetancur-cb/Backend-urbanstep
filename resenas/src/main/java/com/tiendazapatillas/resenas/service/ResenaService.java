/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.tiendazapatillas.resenas.service;

import com.tiendazapatillas.resenas.model.Resena;
import com.tiendazapatillas.resenas.repository.ResenaRepository;
import com.tiendazapatillas.resenas.client.PedidoClient;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class ResenaService {

    private final ResenaRepository repository;
    private final PedidoClient pedidoClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ResenaService(
        ResenaRepository repository,
        PedidoClient pedidoClient
    ) {
        this.repository = repository;
        this.pedidoClient = pedidoClient;
    }

    /** Comprueba la compra del usuario y registra su reseña. */
    public Resena crearResena(Resena resena) {

        if (resena.getUsuarioId() == null
                || resena.getPedidoId() == null
                || resena.getZapatillaId() == null) {
            throw new IllegalArgumentException("Faltan datos de la compra");
        }

        if (resena.getPuntuacion() == null
                || resena.getPuntuacion() < 1
                || resena.getPuntuacion() > 5) {
            throw new IllegalArgumentException(
                "La puntuación debe estar entre 1 y 5"
            );
        }

        if (resena.getComentario() == null
                || resena.getComentario().isBlank()) {
            throw new IllegalArgumentException("Debes escribir un comentario");
        }

        if (resena.getComentario().length() > 1000) {
            throw new IllegalArgumentException(
                "El comentario no puede superar los 1000 caracteres"
            );
        }

        List<Map<String, Object>> pedidos =
            pedidoClient.obtenerPedidos(resena.getUsuarioId());

        String usuarioId = String.valueOf(resena.getUsuarioId());
        String pedidoId = String.valueOf(resena.getPedidoId());
        String zapatillaId = String.valueOf(resena.getZapatillaId());

        pedidos.stream()
            // El pedido debe ser realmente del cliente indicado.
            .filter(p -> pedidoId.equals(String.valueOf(p.get("id"))))
            .filter(p -> usuarioId.equals(String.valueOf(p.get("clienteId"))))
            // Solo se puede reseñar después de recibir el producto.
            .filter(p -> "ENTREGADO".equalsIgnoreCase(
                String.valueOf(p.get("estado")).trim()
            ))
            // Y el producto debe estar en los detalles de ese pedido.
            .filter(p -> {
                Object detallesRaw = p.get("detalles");

                if (!(detallesRaw instanceof List<?> detalles)) {
                    return false;
                }

                return detalles.stream()
                    .filter(Map.class::isInstance)
                    .map(detalle -> (Map<?, ?>) detalle)
                    .anyMatch(detalle -> zapatillaId.equals(
                        String.valueOf(detalle.get("productoId")).trim()
                    ));
            })
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "No puedes reseñar una zapatilla que no hayas comprado y recibido"
            ));

        if (repository.existsByPedidoIdAndZapatillaIdAndUsuarioId(
            resena.getPedidoId(),
            resena.getZapatillaId(),
            resena.getUsuarioId()
        )) {
            throw new IllegalArgumentException(
                "Ya has dejado una reseña para esta zapatilla en este pedido"
            );
        }

        resena.setEstado("PENDIENTE");
        return repository.save(resena);
    }

    /** Consulta las opiniones disponibles para la zapatilla indicada. */
    public List<Resena> obtenerResenasPorZapatilla(
        Long zapatillaId, Integer puntuacion
    ) {
        if (puntuacion != null) {
            return repository
                .findByZapatillaIdAndEstadoAndPuntuacionOrderByFechaCreacionDesc(
                    zapatillaId, "APROBADA", puntuacion
                );
        }

        return repository.findByZapatillaIdAndEstadoOrderByFechaCreacionDesc(
            zapatillaId, "APROBADA"
        );
    }

    /** Consulta las opiniones que todavía necesitan moderación. */
    public List<Resena> obtenerResenasPendientes() {
        return repository.findByEstadoOrderByFechaCreacionAsc("PENDIENTE");
    }

    /** Guarda la decisión de moderación sobre la reseña indicada. */
    public Resena moderarResena(Long id, String nuevoEstado) {

        String estadoLimpio = nuevoEstado.toUpperCase().trim();

        if (!estadoLimpio.equals("APROBADA") &&
            !estadoLimpio.equals("RECHAZADA")) {
            throw new IllegalArgumentException(
                "El estado debe ser APROBADA o RECHAZADA"
            );
        }

        Resena resena = repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Reseña no encontrada")
            );

        resena.setEstado(estadoLimpio);
        return repository.save(resena);
    }
}
