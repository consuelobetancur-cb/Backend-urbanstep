/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.soporte.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.soporte.dto.ActualizarCategoriaDTO;
import com.example.soporte.dto.ActualizarEstadoDTO;
import com.example.soporte.dto.RespuestaSoporteDTO;
import com.example.soporte.dto.SolicitudSoporteRequestDTO;
import com.example.soporte.model.RespuestaSoporte;
import com.example.soporte.model.SolicitudSoporte;
import com.example.soporte.service.SolicitudSoporteService;

import java.util.List;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/soporte")
public class SolicitudSoporteController {

    private final SolicitudSoporteService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public SolicitudSoporteController(
            SolicitudSoporteService service) {
        this.service = service;
    }

    // http://localhost:8086/swagger-ui/index.html

    // enviar formulario
    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping("/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudSoporte crear(
            @Valid @RequestBody SolicitudSoporteRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {
        // El formulario no puede atribuir una consulta a otra cuenta.
        dto.setClienteId(jwt == null ? null : usuarioAutenticado(jwt));
        return service.crear(dto);
    }

    // listar solicitudes para el panel
    /** Consulta todos los registros disponibles para administración. */
    @GetMapping("/admin/solicitudes")
    public List<SolicitudSoporte> listarTodas() {
        return service.listarTodas();
    }

    // Listar solicitudes por cliente
    /** Consulta los registros del cliente indicado. */
    @GetMapping("/clientes/{clienteId}/solicitudes")
    public List<SolicitudSoporte> listarPorCliente(
            @PathVariable Long clienteId, @AuthenticationPrincipal Jwt jwt) {
        if (esAdministrador(jwt)) return service.listarPorCliente(clienteId);
        if (!clienteId.equals(usuarioAutenticado(jwt))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes consultar los tickets de otra cuenta");
        }
        return service.listarDelUsuario(clienteId, jwt.getSubject());
    }

    /** Obtiene los tickets de la identidad verificada, sin aceptar identificadores enviados por el navegador. */
    @GetMapping("/mis-solicitudes")
    public List<SolicitudSoporte> misSolicitudes(@AuthenticationPrincipal Jwt jwt) {
        return service.listarDelUsuario(usuarioAutenticado(jwt), jwt.getSubject());
    }


    /** Busca los registros que coinciden con el criterio recibido. */
    @GetMapping("/solicitudes/{id}")
    public SolicitudSoporte buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        autorizarConsulta(id, jwt);
        return service.buscar(id);
    }

    // consultar respuestas
    /** Consulta las respuestas asociadas a la solicitud de soporte. */
    @GetMapping("/solicitudes/{id}/respuestas")
    public List<RespuestaSoporte> listarRespuestas(
            @PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        autorizarConsulta(id, jwt);
        return service.listarRespuestas(id);
    }

    // responder solicitud
    /** Registra una respuesta administrativa en la solicitud de soporte. */
    @PostMapping("/admin/solicitudes/{id}/respuestas")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaSoporte responder(
            @PathVariable Long id,
            @Valid @RequestBody RespuestaSoporteDTO dto,
            @AuthenticationPrincipal Jwt jwt) {
        // La identidad procede del JWT verificado, nunca del identificador enviado en el formulario.
        dto.setAdministradorId(usuarioAutenticado(jwt));
        return service.responder(id, dto);
    }

    /** Recupera el identificador del token validado y rechaza identidades incompletas. */
    private Long usuarioAutenticado(Jwt jwt) {
        Object identificador = jwt == null ? null : jwt.getClaim("userId");
        if (identificador == null && jwt != null) identificador = jwt.getClaim("id");
        try {
            long id = Long.parseLong(String.valueOf(identificador));
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Un token sin identificador válido no permite atribuir operaciones a una cuenta.
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "El token no contiene un identificador válido de usuario");
    }

    /** Reconoce administradores por los roles del token validado. */
    private boolean esAdministrador(Jwt jwt) {
        List<String> roles = jwt == null ? null : jwt.getClaimAsStringList("roles");
        return roles != null && roles.stream().anyMatch(rol ->
                List.of("ADMIN", "ADMINISTRADOR", "ROLE_ADMIN", "ROLE_ADMINISTRADOR").contains(rol));
    }

    /** Impide leer conversaciones ajenas; las consultas antiguas se verifican contra el correo del JWT. */
    private void autorizarConsulta(Long id, Jwt jwt) {
        if (esAdministrador(jwt)) return;
        Long usuarioId = usuarioAutenticado(jwt);
        SolicitudSoporte solicitud = service.buscar(id);
        boolean propia = solicitud.getClienteId() != null
                ? solicitud.getClienteId().equals(usuarioId)
                : solicitud.getCorreo() != null && solicitud.getCorreo().trim().equalsIgnoreCase(jwt.getSubject());
        if (!propia) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes consultar este ticket");
    }

    // cambiar estado o cerrar solicitud
    /** Guarda el nuevo estado del registro indicado. */
    @PatchMapping("/admin/solicitudes/{id}/estado")
    public SolicitudSoporte actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoDTO dto) {
        return service.actualizarEstado(id, dto);
    }

    // categorizar solicitud
    /** Guarda la categoría asignada a la solicitud de soporte. */
    @PatchMapping("/admin/solicitudes/{id}/categoria")
    public SolicitudSoporte actualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarCategoriaDTO dto) {
        return service.actualizarCategoria(id, dto);
    }
}
