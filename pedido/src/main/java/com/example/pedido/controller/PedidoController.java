/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.pedido.controller;


import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.example.pedido.dto.ActualizarEstadoDTO;
import com.example.pedido.dto.CrearPedidoDTO;
import com.example.pedido.enums.EstadoPedido;
import com.example.pedido.model.Pedido;
import com.example.pedido.service.PedidoService;

import java.time.LocalDateTime;
import java.util.List;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PedidoController(PedidoService service) {
        this.service = service;
    }

    // http://localhost:8087/swagger-ui/index.html
    
    // Crear pedido
    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    public Pedido crear(@Valid @RequestBody CrearPedidoDTO dto) {
        return service.crear(dto);
    }

    // Historial del cliente
    /** Devuelve los registros anteriores del cliente indicado. */
    @GetMapping("/cliente/{clienteId}")
    public List<Pedido> historial(@PathVariable Long clienteId) {
        return service.historial(clienteId);
    }

    // Detalle de un pedido
    /** Consulta el detalle del pedido perteneciente al cliente indicado. */
    @GetMapping("/{pedidoId}/cliente/{clienteId}")
    public Pedido detalleCliente(
            @PathVariable Long pedidoId,
            @PathVariable Long clienteId) {
        return service.obtenerDeCliente(pedidoId, clienteId);
    }

    
    // Consultar un pedido por su ID
    /** Consulta el elemento correspondiente al identificador recibido. */
    @GetMapping("/{id}")
    public Pedido obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    // Listar pedidos con filtros de administración
    /** Consulta los registros disponibles para administración. */
    @GetMapping("/admin")
    public List<Pedido> listarAdmin(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime hasta) {

        return service.listarAdmin(estado, clienteId, desde, hasta);
    }

    // Actualizar estado
    /** Envía el nuevo estado y actualiza la información mostrada. */
    @PatchMapping("/{id}/estado")
    public Pedido cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoDTO dto) {
        return service.actualizarEstado(id, dto.getEstado());
    }

    //Cancelar pedido
    /** Solicita la cancelación del registro indicado. */
    @PatchMapping("/{id}/cancelar")
    public Pedido cancelar(
            @PathVariable Long id,
            @RequestParam Long clienteId) {
        return service.cancelar(id, clienteId);
    }
}
