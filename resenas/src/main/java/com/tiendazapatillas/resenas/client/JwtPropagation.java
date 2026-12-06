/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.tiendazapatillas.resenas.client;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
public final class JwtPropagation {
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    private JwtPropagation() {}
    /** Prepara el cliente HTTP utilizado para comunicarse con otros servicios. */
    public static RestTemplate restTemplate(RestTemplate template) {
        template.getInterceptors().add((request, body, execution) -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String token = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (token != null) request.getHeaders().set(HttpHeaders.AUTHORIZATION, token);
            }
            return execution.execute(request, body);
        });
        return template;
    }
}
