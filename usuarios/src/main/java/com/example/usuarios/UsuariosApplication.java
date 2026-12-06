/** Define el punto de inicio del microservicio. */
package com.example.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Define el punto de inicio del microservicio. */
@SpringBootApplication
public class UsuariosApplication {

	/** Inicia el servicio y permite que Spring configure sus componentes. */
	public static void main(String[] args) {
		SpringApplication.run(UsuariosApplication.class, args);
	}

}
