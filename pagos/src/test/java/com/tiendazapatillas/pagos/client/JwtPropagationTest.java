/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.tiendazapatillas.pagos.client;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class JwtPropagationTest {
    /** Retira el estado temporal utilizado por la operación. */
    @AfterEach
    void limpiar() { RequestContextHolder.resetRequestAttributes(); }

    /** Configura las dependencias simuladas necesarias para las pruebas. */
    private void preparar() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba");
        request.addHeader("X-Auth-Roles", "ADMIN");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    /** Verifica el escenario: rest template reenvia bearer sin identidad declarada. */
    @Test
    void restTemplateReenviaBearerSinIdentidadDeclarada() {
        preparar();
        RestTemplate template = JwtPropagation.restTemplate(new RestTemplate());
        MockRestServiceServer server = MockRestServiceServer.bindTo(template).build();
        server.expect(requestTo("http://pedido/api/pedidos/1"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba"))
                .andExpect(headerDoesNotExist("X-Auth-Roles"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        template.getForObject("http://pedido/api/pedidos/1", String.class);
        server.verify();
    }

    /** Verifica el escenario: rest client reenvia bearer sin identidad declarada. */
    @Test
    void restClientReenviaBearerSinIdentidadDeclarada() {
        preparar();
        var builder = JwtPropagation.restClient("http://pedido");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://pedido/api/pedidos/admin"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba"))
                .andExpect(headerDoesNotExist("X-Auth-Roles"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        builder.build().get().uri("/api/pedidos/admin").retrieve().body(String.class);
        server.verify();
    }
}
