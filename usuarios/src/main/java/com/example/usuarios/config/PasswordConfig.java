/** Configura los componentes compartidos utilizados por el servicio. */
package com.example.usuarios.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Configura los componentes compartidos utilizados por el servicio. */
@Configuration
public class PasswordConfig {

    /** Configura BCrypt para comprobar y generar hashes de contraseñas. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
