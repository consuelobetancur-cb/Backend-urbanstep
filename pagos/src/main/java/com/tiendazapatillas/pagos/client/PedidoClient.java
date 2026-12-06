/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */

package com.tiendazapatillas.pagos.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class PedidoClient {

    private final RestTemplate restTemplate;
    private final String pedidoUrl;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PedidoClient(
            RestTemplate restTemplate,
            @Value("${pedido.url}") String pedidoUrl) {

        this.restTemplate = restTemplate;
        this.pedidoUrl = pedidoUrl;
    }

    /** Consulta los datos del pedido indicado. */
    public PedidoDTO obtenerPedido(Long pedidoId) {
        String url = pedidoUrl + "/api/pedidos/" + pedidoId;

        return restTemplate.getForObject(url, PedidoDTO.class);
    }

    /** Marca el pedido como pagado después de procesar el pago. */
    public void actualizarEstadoPagado(Long pedidoId) {
        String url = pedidoUrl + "/api/pedidos/"
                + pedidoId + "/estado";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(
                        Map.of("estado", "PAGADO"),
                        headers
                );

        restTemplate.exchange(
                url,
                HttpMethod.PATCH,
                request,
                Void.class
        );
    }

    /** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
    public record PedidoDTO(
            Long id,
            Long clienteId,
            BigDecimal total,
            String estado,
            java.util.List<DetalleDTO> detalles
    ) {}

    /** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
    public record DetalleDTO(
            Long productoId,
            String talla,
            Integer cantidad
    ) {}
}
