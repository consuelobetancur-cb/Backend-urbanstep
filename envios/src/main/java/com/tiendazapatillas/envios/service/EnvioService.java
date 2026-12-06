/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.tiendazapatillas.envios.service;

import com.tiendazapatillas.envios.client.PedidoClient;
import com.tiendazapatillas.envios.model.Envio;
import com.tiendazapatillas.envios.repository.EnvioRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class EnvioService {

    private final EnvioRepository repository;
    private final PedidoClient pedidoClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public EnvioService(
            EnvioRepository repository,
            PedidoClient pedidoClient) {

        this.repository = repository;
        this.pedidoClient = pedidoClient;
    }

    // COTIZAR COSTO DE ENVÍO
    /** Calcula el costo del despacho según el destino y el método elegido. */
    public Map<String, Object> cotizarEnvio(
            String region,
            String comuna) {

        String regLimpia = region.trim().toLowerCase();

        if (regLimpia.contains("aysen")
                || regLimpia.contains("magallanes")) {

            throw new IllegalArgumentException(
                    "Lo sentimos, actualmente no tenemos cobertura de despacho para su zona."
            );
        }

        BigDecimal costo =
                regLimpia.contains("biobío")
                        || regLimpia.contains("biobio")
                        ? new BigDecimal("3500.00")
                        : new BigDecimal("6500.00");

        return Map.of(
                "region", region,
                "costo", costo
        );
    }

    // LISTAR ENVÍOS
    /** Consulta los envíos registrados. */
    public List<Envio> listarEnvios() {
        return repository.findAll();
    }

    // CREAR ENVÍO
    /** Registra el envío con el destino y el pedido recibidos. */
    public Envio crearEnvio(Envio envio) {

        if (repository.findByPedidoId(envio.getPedidoId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un registro de envío para el pedido indicado"
            );
        }

        if (envio.getMetodoEnvio()
                .equalsIgnoreCase("RETIRO_TIENDA")) {

            envio.setCosto(BigDecimal.ZERO);
        }

        return repository.save(envio);
    }

    // ASIGNAR TRACKING
    /** Guarda el transportista y el número de seguimiento del envío. */
    public Envio asignarTracking(
            Long envioId,
            String courier,
            String trackingNumber) {

        Envio envio = repository.findById(envioId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Envío no encontrado"
                        ));

        envio.setCourier(courier);
        envio.setTrackingNumber(trackingNumber);
        envio.setEstado("DESPACHADO");
        envio.setFechaActualizacion(LocalDateTime.now());

        return repository.save(envio);
    }

    // ACTUALIZAR ESTADO DEL ENVÍO
    /** Guarda el nuevo estado del registro indicado. */
    public Envio actualizarEstado(
            Long envioId,
            String nuevoEstado,
            String incidencia) {

        Envio envio = repository.findById(envioId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Envío no encontrado"
                        ));

        String estado = nuevoEstado.toUpperCase().trim();

        envio.setEstado(estado);
        envio.setFechaActualizacion(LocalDateTime.now());

        if (incidencia != null && !incidencia.isEmpty()) {

            String historial = envio.getIncidencias() == null
                    ? ""
                    : envio.getIncidencias() + " | ";

            envio.setIncidencias(historial + incidencia);
        }

        Envio envioGuardado = repository.save(envio);

        // SINCRONIZAR PEDIDO CUANDO EL ENVÍO SE ENTREGA
        if ("ENTREGADO".equals(estado)) {

            pedidoClient.actualizarEstado(
                    envio.getPedidoId(),
                    "ENTREGADO"
            );
        }

        return envioGuardado;
    }

    // CONSULTAR ENVÍO POR PEDIDO
    /** Consulta el envío asociado al pedido indicado. */
    public Envio consultarPorPedido(Long pedidoId) {

        return repository.findByPedidoId(pedidoId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No hay información de envío para este pedido"
                        ));
    }
}
