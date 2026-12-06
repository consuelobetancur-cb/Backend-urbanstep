/** Define el punto de inicio del microservicio. */
package com.example.carrito;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/** Define el punto de inicio del microservicio. */
@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.carrito.client")
public class CarritoApplication {

	/** Inicia el servicio y permite que Spring configure sus componentes. */
	public static void main(String[] args) {
		SpringApplication.run(CarritoApplication.class, args);
	}

    /** Prepara el cliente HTTP utilizado para comunicarse con otros servicios. */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
