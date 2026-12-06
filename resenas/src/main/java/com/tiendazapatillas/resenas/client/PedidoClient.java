/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */

package com.tiendazapatillas.resenas.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class PedidoClient {

    private final RestTemplate restTemplate = JwtPropagation.restTemplate(new RestTemplate());

    /** Consulta los pedidos del período seleccionado. */
    public List<Map<String, Object>> obtenerPedidos(Long clienteId) {
        try {
            List<?> pedidos = restTemplate.getForObject(
                "http://localhost:8087/api/pedidos/cliente/" + clienteId,
                List.class
            );

            if (pedidos == null) {
                return List.of();
            }

            return pedidos.stream()
                .map(p -> (Map<String, Object>) p)
                .toList();

        } catch (RestClientException e) {
            throw new IllegalStateException(
                "No fue posible consultar los pedidos del cliente"
            );
        }
    }
}
