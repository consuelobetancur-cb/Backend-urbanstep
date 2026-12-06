/** Define el punto de inicio del microservicio. */
package com.tiendazapatillas.productos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Define el punto de inicio del microservicio. */
@SpringBootApplication
public class ProductosApplication {

	/** Inicia el servicio y permite que Spring configure sus componentes. */
	public static void main(String[] args) {
		SpringApplication.run(ProductosApplication.class, args);
	}

}
