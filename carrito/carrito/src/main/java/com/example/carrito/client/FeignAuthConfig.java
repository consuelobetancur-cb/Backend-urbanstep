/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.carrito.client;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Configuration
public class FeignAuthConfig {
    /** Propaga el JWT de la solicitud actual a las llamadas entre servicios. */
    @Bean
    public RequestInterceptor jwtRequestInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String authorization = attributes.getRequest().getHeader("Authorization");
                if (authorization != null) template.header("Authorization", authorization);
            }
        };
    }
}
