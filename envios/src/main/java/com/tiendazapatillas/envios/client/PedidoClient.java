/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.tiendazapatillas.envios.client;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class PedidoClient {

    private static final List<String> AUTH_HEADERS = List.of(
            "Authorization",
            "X-Auth-User-Id",
            "X-Auth-User-Email",
            "X-Auth-Roles"
    );

    private final RestClient restClient = RestClient.create("http://localhost:8087");

    /** Guarda el nuevo estado del registro indicado. */
    public void actualizarEstado(Long pedidoId, String estado) {
        RestClient.RequestBodySpec requestSpec = restClient.patch()
                .uri("/api/pedidos/{id}/estado", pedidoId)
                .contentType(MediaType.APPLICATION_JSON);

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            for (String headerName : AUTH_HEADERS) {
                String value = request.getHeader(headerName);
                if (value != null && !value.isBlank()) {
                    requestSpec = requestSpec.header(headerName, value);
                }
            }
        }

        requestSpec
                .body(Map.of("estado", estado))
                .retrieve()
                .toBodilessEntity();
    }
}
