/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.gateway.security;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class JwtAuthenticationFilterTest {

    private static final String SECRET = "UrbanStepClaveSecretaSuperSegura2026!";

    private JwtAuthenticationFilter filtro;

    /** Prepara la configuración y las dependencias simuladas antes de cada prueba. */
    @BeforeEach
    void configurar() {
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "issuer", "urbanstep");
        filtro = new JwtAuthenticationFilter(jwtService);
    }

    /** Verifica el escenario: ruta publica no requiere token. */
    @Test
    void rutaPublicaNoRequiereToken() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/zapatillas");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filtro.doFilter(request, response, new MockFilterChain());

        assertEquals(200, response.getStatus());
    }

    /** Verifica el escenario: ruta protegida sin token devuelve401. */
    @Test
    void rutaProtegidaSinTokenDevuelve401() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/carrito/1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filtro.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }

    /** Verifica el escenario: token invalido devuelve401. */
    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/carrito/1");
        request.addHeader("Authorization", "Bearer token.no.valido");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filtro.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }

    /** Verifica el escenario: cliente no puede acceder aruta de admin. */
    @Test
    void clienteNoPuedeAccederARutaDeAdmin() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/usuarios");
        request.addHeader("Authorization", "Bearer " + token("CLIENTE"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        filtro.doFilter(request, response, new MockFilterChain());

        assertEquals(403, response.getStatus());
    }

    /** Verifica el escenario: admin accede yrecibe headers de identidad. */
    @Test
    void adminAccedeYRecibeHeadersDeIdentidad() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/usuarios");
        request.addHeader("Authorization", "Bearer " + token("ADMIN"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(request, response, cadena);

        assertEquals(200, response.getStatus());
        HttpServletRequest enviada = (HttpServletRequest) cadena.getRequest();
        assertEquals("7", enviada.getHeader(JwtAuthenticationFilter.HEADER_USER_ID));
        assertEquals("cliente@urbanstep.cl", enviada.getHeader(JwtAuthenticationFilter.HEADER_USER_EMAIL));
        assertEquals("ADMIN", enviada.getHeader(JwtAuthenticationFilter.HEADER_ROLES));
    }

    /** Verifica el escenario: cliente no puede suplantar roles con headers. */
    @Test
    void clienteNoPuedeSuplantarRolesConHeaders() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/carrito/1");
        request.addHeader("Authorization", "Bearer " + token("CLIENTE"));
        request.addHeader(JwtAuthenticationFilter.HEADER_ROLES, "ADMIN");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(request, response, cadena);

        assertEquals(200, response.getStatus());
        HttpServletRequest enviada = (HttpServletRequest) cadena.getRequest();
        assertEquals("CLIENTE", enviada.getHeader(JwtAuthenticationFilter.HEADER_ROLES));
    }

    /** Verifica el escenario: token expirado devuelve401. */
    @Test
    void tokenExpiradoDevuelve401() throws Exception {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String expirado = Jwts.builder()
                .subject("cliente@urbanstep.cl")
                .claims(Map.of("userId", 7, "roles", List.of("CLIENTE")))
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .issuer("urbanstep")
                .signWith(key)
                .compact();

        MockHttpServletRequest request = request("GET", "/api/carrito/1");
        request.addHeader("Authorization", "Bearer " + expirado);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filtro.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
        assertNull(response.getHeader("X-Auth-Roles"));
    }

    /** Prepara una solicitud HTTP de prueba con el método y la ruta indicados. */
    private MockHttpServletRequest request(String metodo, String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(metodo);
        request.setRequestURI(uri);
        return request;
    }

    /** Construye un JWT de prueba con los datos y la vigencia indicados. */
    private String token(String rol) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject("cliente@urbanstep.cl")
                .claims(Map.of("userId", 7, "roles", List.of(rol), "rol", rol))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .issuer("urbanstep")
                .signWith(key)
                .compact();
    }
}
