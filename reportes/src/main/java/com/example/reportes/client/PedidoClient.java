/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.reportes.client;

import com.example.reportes.dto.ReportePedidosDTO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class PedidoClient {

    private final RestClient restClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PedidoClient(
            @Value("${pedido.service.url}") String url) {

        this.restClient = JwtPropagation.restClient(url)
                .build();
    }

    // Obtener todos los pedidos del administrador
    /** Consulta los pedidos disponibles para elaborar reportes. */
    public List<ReportePedidosDTO> listarPedidos() {

        return restClient.get()
                .uri("/api/pedidos/admin")
                .retrieve()
                .body(new ParameterizedTypeReference<List<ReportePedidosDTO>>() {});
    }
}
