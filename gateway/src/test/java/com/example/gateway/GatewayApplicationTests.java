/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import com.example.gateway.security.JwtVerificationFilter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
@SpringBootTest(properties = "jwt.secret=clave-exclusiva-de-pruebas-de-mas-de-32-bytes")
class GatewayApplicationTests {

    @Autowired
    private ApplicationContext context;

	/** Comprueba que el contexto del servicio pueda iniciarse. */
	@Test
	void contextLoads() {

        FilterRegistrationBean<?> filtro = context.getBean("jwtVerificationFilterRegistration", FilterRegistrationBean.class);
        assertInstanceOf(JwtVerificationFilter.class, filtro.getFilter());
        long cantidad = context.getBeansOfType(FilterRegistrationBean.class).values().stream()
                .filter(registro -> registro.getFilter() instanceof JwtVerificationFilter).count();
        assertEquals(1, cantidad);
	}

}
