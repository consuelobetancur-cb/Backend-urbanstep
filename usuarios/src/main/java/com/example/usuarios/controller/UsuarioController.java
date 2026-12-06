/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.usuarios.controller;

import com.example.usuarios.dto.*;
import com.example.usuarios.model.Usuario;
import com.example.usuarios.security.JwtService;
import com.example.usuarios.service.UsuarioService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;
    private final JwtService jwtService;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public UsuarioController(UsuarioService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    // http://localhost:8084/swagger-ui/index.html

    /** Construye los datos públicos del usuario sin incluir su contraseña. */
    private Map<String, Object> respuesta(Usuario u) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", u.getId());
        map.put("rut", u.getRut() != null ? u.getRut() : "");
        map.put("nombre", u.getNombre() != null ? u.getNombre() : "");
        map.put("apellidoPaterno", u.getApellidoPaterno() != null ? u.getApellidoPaterno() : "");
        map.put("apellidoMaterno", u.getApellidoMaterno() != null ? u.getApellidoMaterno() : "");
        map.put("correo", u.getCorreo() != null ? u.getCorreo() : "");
        map.put("rol", u.getRol() != null ? u.getRol().name() : "");
        map.put("region", u.getRegion() != null ? u.getRegion() : "");
        map.put("comuna", u.getComuna() != null ? u.getComuna() : "");
        map.put("direccion", u.getDireccion() != null ? u.getDireccion() : "");
        map.put("referencias", u.getReferencias() != null ? u.getReferencias() : "");
        return map;
    }

    /** Valida y registra los datos enviados. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registrar(
            @Valid @RequestBody RegistroUsuarioDTO dto) {
        return respuesta(service.registrar(dto));
    }

    /** Comprueba las credenciales y devuelve los datos del usuario con su JWT. */
    @PostMapping("/login")
    public Map<String, Object> login(
            @Valid @RequestBody LoginDTO dto) {
        Usuario usuario = service.iniciarSesion(dto);
        Map<String, Object> body = respuesta(usuario);
        body.put("token", jwtService.generarToken(usuario));
        return body;
    }

    /** Busca los registros que coinciden con el criterio recibido. */
    @GetMapping("/{id}")
    public Map<String, Object> buscar(@PathVariable Long id) {
        return respuesta(service.buscarPorId(id));
    }

    /** Guarda los cambios del elemento indicado. */
    @PutMapping("/{id}")
    public Map<String, Object> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPerfilDTO dto) {
        return respuesta(service.actualizarPerfil(id, dto));
    }

    /** Consulta la colección de registros disponible. */
    @GetMapping
    public List listar() {
        return service.listarUsuarios()
                .stream()
                .map(this::respuesta)
                .toList();
    }

    /** Valida la nueva contraseña y sustituye únicamente su hash BCrypt. */
    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(@PathVariable Long id, @Valid @RequestBody CambiarPasswordDTO dto) {
        service.cambiarPassword(id, dto);
    }
}
