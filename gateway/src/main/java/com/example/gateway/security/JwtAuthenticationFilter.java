/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.gateway.security;


/** Compatibilidad con las pruebas y clientes del filtro original del Gateway. */
public class JwtAuthenticationFilter extends JwtVerificationFilter {
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public JwtAuthenticationFilter(JwtService jwtService) { super(jwtService); }
}
