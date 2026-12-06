/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.pedido.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@FeignClient(
    name = "usuarios-service",
    url = "${usuarios.service.url}"
)
public interface UsuariosClient {

    /** Consulta los datos del usuario en el servicio de usuarios. */
    @GetMapping("/api/usuarios/{id}")
    UsuarioDTO obtenerUsuario(@PathVariable("id") Long id);

    /** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
    record UsuarioDTO(
        Long id,
        String nombre,
        String email,
        String rol
    ) {}
}
