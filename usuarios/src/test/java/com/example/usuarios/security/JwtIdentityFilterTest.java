/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.usuarios.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class JwtIdentityFilterTest {
    private static final String SECRET = "clave-exclusiva-de-pruebas-de-mas-de-32-bytes";

    /** Define la autenticación JWT o las reglas de autorización de este servicio. */
    @Configuration
    @EnableWebMvc
    @Import(SecurityConfig.class)
    static class TestWeb {}

    /** Verifica el escenario: valida jwt dentro de usuarios sin depender del gateway. */
    @Test
    void validaJwtDentroDeUsuariosSinDependerDelGateway() {
        var decoder = new SecurityConfig().jwtDecoder(SECRET, "urbanstep");
        assertEquals("cliente@ejemplo.com", decoder.decode(token("CLIENTE", SECRET, "urbanstep", 60_000)).getSubject());
        for (String token : List.of("inventado", token("CLIENTE", SECRET, "urbanstep", -60_000),
                token("CLIENTE", SECRET, "otro", 60_000), token("CLIENTE", SECRET + "otra", "urbanstep", 60_000))) {
            assertThrows(JwtException.class, () -> decoder.decode(token));
        }
    }

    /** Verifica el escenario: cabeceras no autentican yse comprueban roles. */
    @Test
    void cabecerasNoAutenticanYSeCompruebanRoles() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET).run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    mvc.perform(get("/api/usuarios").header("X-Auth-Roles", "ADMIN")
                            .header("X-Auth-User-Email", "admin@ejemplo.com")).andExpect(status().isUnauthorized())
                            .andExpect(header().string("WWW-Authenticate", "Bearer"));
                    mvc.perform(get("/api/usuarios").header("Authorization", "Basic YWRtaW46YWRtaW4="))
                            .andExpect(status().isUnauthorized())
                            .andExpect(header().string("WWW-Authenticate", "Bearer"));
                    mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token("CLIENTE", SECRET, "urbanstep", 60_000)))
                            .andExpect(status().isForbidden());
                    // No hay controladores ni base de datos en esta prueba: 404 confirma que superó el filtro.
                    mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token("ADMIN", SECRET, "urbanstep", 60_000)))
                            .andExpect(status().isNotFound());
                    mvc.perform(post("/api/usuarios/login")).andExpect(status().isNotFound());
                    mvc.perform(patch("/api/usuarios/7/password")).andExpect(status().isUnauthorized());
                    mvc.perform(patch("/api/usuarios/7/password").header("Authorization", "Bearer " + token("CLIENTE", SECRET, "urbanstep", 60_000)))
                            .andExpect(status().isForbidden());
                    mvc.perform(patch("/api/usuarios/7/password").header("Authorization", "Bearer " + token("ADMIN", SECRET, "urbanstep", 60_000)))
                            .andExpect(status().isNotFound());
                    mvc.perform(get("/api/usuarios/7").header("Authorization", "Bearer " + token("CLIENTE", SECRET, "urbanstep", 60_000)))
                            .andExpect(status().isNotFound());
                });
    }

    /** Construye un JWT de prueba con los datos y la vigencia indicados. */
    private String token(String rol, String secret, String issuer, long duracion) {
        return Jwts.builder().subject("cliente@ejemplo.com").issuer(issuer)
                .claim("roles", List.of(rol)).claim("userId", 7)
                .expiration(new Date(System.currentTimeMillis() + duracion))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).compact();
    }
}
