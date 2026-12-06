/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.gateway.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/** Define la autenticación JWT o las reglas de autorización de este servicio. */
@Configuration
public class GatewaySecurityConfig {

    /** Registra el filtro que verifica los JWT antes de atender solicitudes. */
    @Bean
    public FilterRegistrationBean<JwtVerificationFilter> jwtVerificationFilterRegistration(JwtVerifier jwtService) {
        FilterRegistrationBean<JwtVerificationFilter> registro =
                new FilterRegistrationBean<>(new JwtVerificationFilter(jwtService));
        registro.addUrlPatterns("/*");
        // Debe ejecutarse antes de que el Gateway enrute la peticion.
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }
}
