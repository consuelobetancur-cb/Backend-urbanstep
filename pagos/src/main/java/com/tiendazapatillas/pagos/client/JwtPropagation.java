/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.tiendazapatillas.pagos.client;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Reenvía únicamente el Bearer; el destino vuelve a validar y reconstruir la identidad. */
public final class JwtPropagation {
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    private JwtPropagation() {}

    /** Recupera la autorización que debe propagarse a la solicitud interna. */
    public static String authorization() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
        }
        return null;
    }

    /** Configura el cliente HTTP y la propagación de la autorización. */
    public static RestClient.Builder restClient(String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).requestInterceptor((request, body, execution) -> {
            String token = authorization();
            if (token != null) request.getHeaders().set(HttpHeaders.AUTHORIZATION, token);
            return execution.execute(request, body);
        });
    }

    /** Prepara el cliente HTTP utilizado para comunicarse con otros servicios. */
    public static RestTemplate restTemplate(RestTemplate template) {
        template.getInterceptors().add((request, body, execution) -> {
            String token = authorization();
            if (token != null) request.getHeaders().set(HttpHeaders.AUTHORIZATION, token);
            return execution.execute(request, body);
        });
        return template;
    }
}
