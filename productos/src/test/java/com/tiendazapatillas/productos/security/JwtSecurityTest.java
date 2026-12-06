/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.tiendazapatillas.productos.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import java.util.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Solo contexto web de pruebas; no utiliza repositorios ni modifica catalogo_db. */
class JwtSecurityTest {
    private static final String SECRET = "01234567890123456789012345678901";

    /** Define la autenticación JWT o las reglas de autorización de este servicio. */
    @Configuration
    @EnableWebMvc
    @Import(SecurityConfig.class)
    static class TestWeb {}

    /** Verifica el escenario: catalogo publico ymovimientos privados con permisos. */
    @Test
    void catalogoPublicoYMovimientosPrivadosConPermisos() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET).run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    // Sin controladores: 404 significa que la petición superó la seguridad.
                    mvc.perform(get("/api/zapatillas")).andExpect(status().isNotFound());
                    mvc.perform(get("/api/inventario/zapatilla/1")).andExpect(status().isNotFound());
                    mvc.perform(post("/api/inventario/13/movimiento")).andExpect(status().isUnauthorized());
                    mvc.perform(post("/api/inventario/13/movimiento").header("Authorization", "Bearer inventado"))
                            .andExpect(status().isUnauthorized());
                    mvc.perform(post("/api/inventario/13/movimiento").header("X-Auth-Roles", "ADMIN"))
                            .andExpect(status().isUnauthorized());
                    mvc.perform(post("/api/inventario/13/movimiento").header("Authorization", "Bearer " + token("CLIENTE", Map.of())))
                            .andExpect(status().isForbidden());
                    mvc.perform(post("/api/inventario/13/movimiento").header("Authorization", "Bearer " + token("ADMIN", Map.of())))
                            .andExpect(status().isNotFound());
                });
    }

    /** Verifica el escenario: credencial de pagos solo permite descuento. */
    @Test
    void credencialDePagosSoloPermiteDescuento() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET).run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    String servicio = token("", Map.of("service", "pagos", "scope", "inventario:descontar", "aud", List.of("productos")));
                    mvc.perform(post("/api/inventario/descontar").header("Authorization", "Bearer " + servicio))
                            .andExpect(status().isNotFound());
                    mvc.perform(post("/api/inventario/13/movimiento").header("Authorization", "Bearer " + servicio))
                            .andExpect(status().isForbidden());
                    mvc.perform(get("/api/inventario/critico").header("Authorization", "Bearer " + servicio))
                            .andExpect(status().isForbidden());
                    mvc.perform(post("/api/inventario/descontar").header("Authorization", "Bearer " + token("CLIENTE", Map.of())))
                            .andExpect(status().isForbidden());
                });
    }

    /** Construye un JWT de prueba con los datos y la vigencia indicados. */
    private String token(String rol, Map<String, Object> extras) throws JOSEException {
        var claims = new JWTClaimsSet.Builder().subject(extras.containsKey("service") ? "servicio:pagos" : "cliente@ejemplo.com")
                .issuer("urbanstep").expirationTime(new Date(System.currentTimeMillis() + 60_000))
                .claim("roles", rol.isEmpty() ? List.of() : List.of(rol));
        extras.forEach(claims::claim);
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims.build());
        jwt.sign(new MACSigner(SECRET));
        return jwt.serialize();
    }
}
