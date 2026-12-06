/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.reportes.client;

import com.example.reportes.dto.ReporteInventarioDTO;
import com.example.reportes.dto.InventarioDTO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class ProductoClient {

    private final RestClient restClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ProductoClient(@Value("${catalogo.service.url}") String url) {
        this.restClient = JwtPropagation.restClient(url)
                .build();
    }

    /** Consulta el catálogo utilizado para elaborar reportes. */
    public List<ReporteInventarioDTO> listarProductos() {
        return restClient.get()
                .uri("/api/zapatillas")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    /** Consulta los registros actuales de inventario. */
    public List<InventarioDTO> listarInventario() {
        return restClient.get()
                .uri("/api/inventario")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
