/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.soporte.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.soporte.dto.UsuarioDTO;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@FeignClient(
    name = "usuarios",
    url = "${usuarios.service.url}"
)
public interface UsuarioClient {

    /** Consulta los datos del usuario en el servicio de usuarios. */
    @GetMapping("/api/usuarios/{id}")
    UsuarioDTO obtenerUsuario(@PathVariable("id") Long id);
}
