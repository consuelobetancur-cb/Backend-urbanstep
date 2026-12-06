/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.carrito.client;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class UsuarioClient {

    private static final List<String> AUTH_HEADERS = List.of(
            "Authorization",
            "X-Auth-User-Id",
            "X-Auth-User-Email",
            "X-Auth-Roles"
    );

    private final RestTemplate restTemplate;
    private final String usuariosUrl;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public UsuarioClient(
            RestTemplate restTemplate,
            @Value("${usuarios.url}") String usuariosUrl) {
        this.restTemplate = restTemplate;
        this.usuariosUrl = usuariosUrl;
    }

    /** Consulta los datos del usuario en el servicio de usuarios. */
    public Object obtenerUsuario(Long clienteId) {
        String url = usuariosUrl + "/api/usuarios/" + clienteId;

        HttpHeaders headers = construirHeadersPropagados();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Object> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    Object.class
            );
            return response.getBody();

        } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException(
                    "No existe el usuario con ID " + clienteId
            );

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "No fue posible comunicarse con ms-usuarios", e
            );
        }
    }

    /** Copia la autorización y los datos de identidad de la solicitud actual. */
    private HttpHeaders construirHeadersPropagados() {
        HttpHeaders headers = new HttpHeaders();
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            for (String headerName : AUTH_HEADERS) {
                String value = request.getHeader(headerName);
                if (value != null && !value.isBlank()) {
                    headers.set(headerName, value);
                }
            }
        }
        return headers;
    }
}
