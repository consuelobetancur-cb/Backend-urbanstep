/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class JwtVerificationFilterTest {
    private static final String SECRET = "clave-exclusiva-de-pruebas-de-mas-de-32-bytes";
    private JwtVerifier verifier;
    private JwtVerificationFilter filter;

    /** Prepara la configuración y las dependencias simuladas antes de cada prueba. */
    @BeforeEach
    void configurar() {
        verifier = new JwtVerifier();
        ReflectionTestUtils.setField(verifier, "secret", SECRET);
        ReflectionTestUtils.setField(verifier, "issuer", "urbanstep");
        filter = new JwtVerificationFilter(verifier);
    }

    /** Verifica el escenario: operaciones privadas sin jwt devuelven401. */
    @ParameterizedTest
    @CsvSource({
            "GET,/api/usuarios", "GET,/api/carrito/1", "GET,/api/pedidos/admin",
            "GET,/api/pagos/1", "GET,/api/envios", "GET,/api/reportes/inventario",
            "GET,/api/resenas/pendientes", "GET,/api/soporte/admin/solicitudes",
            "POST,/api/soporte/admin/solicitudes/7/respuestas",
            "GET,/api/soporte/mis-solicitudes", "GET,/api/soporte/solicitudes/7",
            "GET,/api/soporte/solicitudes/7/respuestas", "GET,/api/soporte/clientes/7/solicitudes",
            "POST,/api/inventario/1/movimiento", "POST,/api/zapatillas",
            "PATCH,/api/usuarios/7/password",
            "GET,/api/inventario/1/historial", "GET,/api/inventario/critico"
    })
    void operacionesPrivadasSinJwtDevuelven401(String metodo, String ruta) throws Exception {
        assertEquals(401, ejecutar(metodo, ruta, null).getStatus());
    }

    /** Verifica el escenario: rutas publicas siguen disponibles. */
    @ParameterizedTest
    @CsvSource({
            "POST,/api/usuarios/login", "POST,/api/usuarios/registro", "GET,/api/zapatillas",
            "GET,/api/categoria", "GET,/api/inventario/zapatilla/1/talla/40",
            "GET,/api/resenas/zapatilla/1", "GET,/api/soporte/faq", "GET,/api/envios/cotizar",
            "POST,/api/soporte/solicitudes", "OPTIONS,/api/usuarios"
    })
    void rutasPublicasSiguenDisponibles(String metodo, String ruta) throws Exception {
        assertEquals(200, ejecutar(metodo, ruta, null).getStatus());
    }

    /** Verifica el escenario: rechaza firma ajena caducidad emisor incorrecto ysin expiracion. */
    @Test
    void rechazaFirmaAjenaCaducidadEmisorIncorrectoYSinExpiracion() throws Exception {
        for (String token : List.of(
                token("CLIENTE", "otra-clave-de-pruebas-de-mas-de-32-bytes", "urbanstep", 60_000L),
                token("CLIENTE", SECRET, "urbanstep", -60_000L),
                token("CLIENTE", SECRET, "otro-emisor", 60_000L),
                token("CLIENTE", SECRET, "urbanstep", null), "token.no.valido")) {
            assertEquals(401, ejecutar("GET", "/api/carrito/1", token).getStatus());
        }
    }

    /** Verifica el escenario: jwt invalido explicito se rechaza incluso en consulta publica. */
    @Test
    void jwtInvalidoExplicitoSeRechazaInclusoEnConsultaPublica() throws Exception {
        assertEquals(401, ejecutar("GET", "/api/zapatillas", "invalido").getStatus());
    }

    /** Verifica el escenario: cliente no puede cambiar stock ni administrar. */
    @Test
    void clienteNoPuedeCambiarStockNiAdministrar() throws Exception {
        String cliente = token("CLIENTE", SECRET, "urbanstep", 60_000L);
        assertEquals(403, ejecutar("POST", "/api/inventario/1/movimiento", cliente).getStatus());
        assertEquals(403, ejecutar("POST", "/api/inventario/descontar", cliente).getStatus());
        assertEquals(403, ejecutar("GET", "/api/usuarios", cliente).getStatus());
        assertEquals(403, ejecutar("PATCH", "/api/usuarios/7/password", cliente).getStatus());
        assertEquals(403, ejecutar("GET", "/api/soporte/admin/solicitudes", cliente).getStatus());
        assertEquals(403, ejecutar("POST", "/api/soporte/admin/solicitudes/7/respuestas", cliente).getStatus());
    }

    /** Verifica el escenario: admin puede administrar. */
    @Test
    void adminPuedeAdministrar() throws Exception {
        for (String rol : List.of("ADMIN", "ADMINISTRADOR", "ROLE_ADMIN")) {
            assertEquals(200, ejecutar("POST", "/api/soporte/admin/solicitudes/7/respuestas",
                    token(rol, SECRET, "urbanstep", 60_000L)).getStatus());
            assertEquals(200, ejecutar("GET", "/api/soporte/admin/solicitudes",
                    token(rol, SECRET, "urbanstep", 60_000L)).getStatus());
            assertEquals(200, ejecutar("PATCH", "/api/usuarios/7/password",
                    token(rol, SECRET, "urbanstep", 60_000L)).getStatus());
            assertEquals(200, ejecutar("POST", "/api/inventario/1/movimiento",
                    token(rol, SECRET, "urbanstep", 60_000L)).getStatus());
        }
    }

    /** Verifica el escenario: token servicio solo puede descontar inventario. */
    @Test
    void tokenServicioSoloPuedeDescontarInventario() throws Exception {
        String token = verifier.crearTokenDescuentoInventario();
        assertEquals(200, ejecutar("POST", "/api/inventario/descontar", token).getStatus());
        assertEquals(403, ejecutar("GET", "/api/usuarios", token).getStatus());
        assertEquals(403, ejecutar("GET", "/api/carrito/1", token).getStatus());
        assertEquals(403, ejecutar("GET", "/api/zapatillas", token).getStatus());
        assertTrue(verifier.extraerRoles(verifier.validar(token)).isEmpty());
    }

    /** Verifica el escenario: no confia en cabeceras falsificadas sin token. */
    @Test
    void noConfiaEnCabecerasFalsificadasSinToken() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/usuarios");
        request.addHeader("X-Auth-Roles", "ADMIN");
        request.addHeader("X-Auth-User-Email", "admin@ejemplo.com");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, response, chain);
        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());
    }

    /** Verifica el escenario: reconstruye identidad desde jwt no desde headers. */
    @Test
    void reconstruyeIdentidadDesdeJwtNoDesdeHeaders() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/carrito/7");
        request.addHeader("Authorization", "Bearer " + token("CLIENTE", SECRET, "urbanstep", 60_000L));
        request.addHeader("X-Auth-Roles", "ADMIN");
        request.addHeader("X-Auth-User-Id", "999");
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        HttpServletRequest verificada = (HttpServletRequest) chain.getRequest();
        assertEquals("CLIENTE", verificada.getHeader("X-Auth-Roles"));
        assertEquals("7", verificada.getHeader("X-Auth-User-Id"));
        assertNotNull(verificada.getAttribute(JwtVerificationFilter.CLAIMS_ATTRIBUTE));
    }

    /** Verifica el escenario: consultas publicas no propagan identidad inventada. */
    @Test
    void consultasPublicasNoPropaganIdentidadInventada() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/zapatillas");
        request.addHeader("X-Auth-Roles", "ADMIN");
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        assertNull(((HttpServletRequest) chain.getRequest()).getHeader("X-Auth-Roles"));
    }

    /** Verifica el escenario: rechaza rutas ambiguas que podrian evitar reglas de rol. */
    @Test
    void rechazaRutasAmbiguasQuePodrianEvitarReglasDeRol() throws Exception {
        for (String ruta : List.of("/api/usuarios;foo", "/api//usuarios", "/api/%75%2fsuarios")) {
            assertEquals(400, ejecutar("GET", ruta,
                    token("CLIENTE", SECRET, "urbanstep", 60_000L)).getStatus());
        }
    }

    /** Ejecuta una solicitud simulada para comprobar la respuesta del filtro. */
    private MockHttpServletResponse ejecutar(String metodo, String ruta, String token) throws Exception {
        MockHttpServletRequest request = request(metodo, ruta);
        if (token != null) request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    /** Prepara una solicitud HTTP de prueba con el método y la ruta indicados. */
    private MockHttpServletRequest request(String metodo, String ruta) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(metodo);
        request.setRequestURI(ruta);
        return request;
    }

    /** Construye un JWT de prueba con los datos y la vigencia indicados. */
    private String token(String rol, String secret, String issuer, Long duracion) {
        var builder = Jwts.builder().subject("cliente@ejemplo.com").issuer(issuer)
                .claim("userId", 7).claim("roles", List.of(rol));
        if (duracion != null) builder.expiration(new Date(System.currentTimeMillis() + duracion));
        return builder.signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).compact();
    }
}
