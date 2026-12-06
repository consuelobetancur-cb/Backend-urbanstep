/** Define el punto de inicio del microservicio. */
package com.tiendazapatillas.pagos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import com.tiendazapatillas.pagos.client.JwtPropagation;

/** Define el punto de inicio del microservicio. */
@SpringBootApplication
public class PagosApplication {

    /** Inicia el servicio y permite que Spring configure sus componentes. */
    public static void main(String[] args) {
        SpringApplication.run(PagosApplication.class, args);
    }

    /** Prepara el cliente HTTP utilizado para comunicarse con otros servicios. */
    @Bean
    public RestTemplate restTemplate() {

        HttpComponentsClientHttpRequestFactory factory =
                new HttpComponentsClientHttpRequestFactory();

        return JwtPropagation.restTemplate(new RestTemplate(factory));
    }
}
