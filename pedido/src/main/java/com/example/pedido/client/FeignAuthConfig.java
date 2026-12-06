/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.pedido.client;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Configuration
public class FeignAuthConfig {

    private static final List<String> AUTH_HEADERS = List.of(
            "Authorization",
            "X-Auth-User-Id",
            "X-Auth-User-Email",
            "X-Auth-Roles"
    );

    /** Propaga la autorización de la solicitud actual a las llamadas entre servicios. */
    @Bean
    public RequestInterceptor authHeadersRequestInterceptor() {
        return template -> {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();
            for (String header : AUTH_HEADERS) {
                String value = request.getHeader(header);
                if (value != null && !value.isBlank()) {
                    template.header(header, value);
                }
            }
        };
    }
}
