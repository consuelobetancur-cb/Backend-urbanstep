/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.pedido.controller;


import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.example.pedido.dto.CrearSolicitudPostventaDTO;
import com.example.pedido.dto.ResolverSolicitudDTO;
import com.example.pedido.enums.EstadoPostventa;
import com.example.pedido.model.SolicitudPostventa;
import com.example.pedido.service.PostventaService;

import java.util.List;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/postventa")
public class PostventaController {

    private final PostventaService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PostventaController(PostventaService service) {
        this.service = service;
    }

    // Cliente crea solicitud de cambio o devolución
    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping("/solicitudes")
    public SolicitudPostventa crear(
            @Valid @RequestBody CrearSolicitudPostventaDTO dto) {
        return service.crear(dto);
    }

    // Cliente consulta sus solicitudes
    /** Devuelve los registros anteriores del cliente indicado. */
    @GetMapping("/cliente/{clienteId}")
    public List<SolicitudPostventa> historial(
            @PathVariable Long clienteId) {
        return service.historialCliente(clienteId);
    }

    //Administración consulta solicitudes
    /** Consulta los registros disponibles para administración. */
    @GetMapping("/admin/solicitudes")
    public List<SolicitudPostventa> listarAdmin(
            @RequestParam(required = false) EstadoPostventa estado) {
        return service.listarAdmin(estado);
    }

    //  Aprobar o rechazar solicitud
    /** Guarda la decisión administrativa sobre la solicitud. */
    @PatchMapping("/solicitudes/{id}/resolver")
    public SolicitudPostventa resolver(
            @PathVariable Long id,
            @Valid @RequestBody ResolverSolicitudDTO dto) {
        return service.resolver(id, dto);
    }
}
