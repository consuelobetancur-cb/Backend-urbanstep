/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.gateway.security;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

/** El Gateway y cada microservicio verifican el JWT de forma independiente. */
@Service
public class JwtService extends JwtVerifier {
    /** Comprueba que la configuración JWT permita emitir y verificar tokens seguros. */
    @PostConstruct
    public void validarConfiguracion() { comprobarConfiguracion(); }
}
