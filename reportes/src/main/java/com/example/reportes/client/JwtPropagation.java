/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.reportes.client;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
public final class JwtPropagation {
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    private JwtPropagation() {}
    /** Configura el cliente HTTP y la propagación de la autorización. */
    public static RestClient.Builder restClient(String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).requestInterceptor((request, body, execution) -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String token = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (token != null) request.getHeaders().set(HttpHeaders.AUTHORIZATION, token);
            }
            return execution.execute(request, body);
        });
    }
}
