/** Define el punto de inicio del microservicio. */
package com.example.pedido;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/** Define el punto de inicio del microservicio. */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.example.pedido.client"})
public class PedidoApplication {

	/** Inicia el servicio y permite que Spring configure sus componentes. */
	public static void main(String[] args) {
		SpringApplication.run(PedidoApplication.class, args);
	}

}
