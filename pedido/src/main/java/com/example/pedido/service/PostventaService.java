/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.pedido.service;

import com.example.pedido.dto.CrearSolicitudPostventaDTO;
import com.example.pedido.dto.ResolverSolicitudDTO;
import com.example.pedido.enums.EstadoPedido;
import com.example.pedido.enums.EstadoPostventa;
import com.example.pedido.model.Pedido;
import com.example.pedido.model.SolicitudPostventa;
import com.example.pedido.repository.SolicitudPostventaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class PostventaService {

    private final SolicitudPostventaRepository solicitudes;
    private final PedidoService pedidos;
    private final NotificacionService notificaciones;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PostventaService(
            SolicitudPostventaRepository solicitudes,
            PedidoService pedidos,
            NotificacionService notificaciones) {
        this.solicitudes = solicitudes;
        this.pedidos = pedidos;
        this.notificaciones = notificaciones;
    }

    /** Registra un nuevo elemento con los datos recibidos. */
    @Transactional
    public SolicitudPostventa crear(CrearSolicitudPostventaDTO dto) {

        Pedido pedido = pedidos.obtenerDeCliente(
                dto.getPedidoId(),
                dto.getClienteId()
        );

        if (pedido.getEstado() != EstadoPedido.ENTREGADO
                || pedido.getFechaEntrega() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se aceptan solicitudes para pedidos entregados"
            );
        }

        if (pedido.getFechaEntrega().isBefore(
                LocalDateTime.now().minusDays(30))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El plazo para solicitar cambio o devolución es de 30 días"
            );
        }

        if (dto.getFotos() != null && dto.getFotos().size() > 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Puedes adjuntar un máximo de 3 fotos"
            );
        }

        SolicitudPostventa solicitud = new SolicitudPostventa();

        solicitud.setPedidoId(dto.getPedidoId());
        solicitud.setClienteId(dto.getClienteId());
        solicitud.setTipo(dto.getTipo());
        solicitud.setMotivo(dto.getMotivo());
        solicitud.setFotos(dto.getFotos());

        SolicitudPostventa guardada = solicitudes.save(solicitud);

        notificaciones.notificar(
                dto.getClienteId(),
                "Recibimos tu solicitud postventa #" + guardada.getId()
        );

        return guardada;
    }

    // Consultar solicitudes de un cliente
    /** Consulta las solicitudes anteriores del cliente. */
    public List<SolicitudPostventa> historialCliente(Long clienteId) {
        return solicitudes
                .findByClienteIdOrderByFechaSolicitudDesc(clienteId);
    }


    /** Consulta los registros disponibles para administración. */
    public List<SolicitudPostventa> listarAdmin(
            EstadoPostventa estado) {

        if (estado == null) {
            return solicitudes.findAll();
        }

        return solicitudes.findByEstado(estado);
    }

    /** Guarda la decisión administrativa sobre la solicitud. */
    @Transactional
    public SolicitudPostventa resolver(
            Long id,
            ResolverSolicitudDTO dto) {

        SolicitudPostventa solicitud = solicitudes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Solicitud postventa no encontrada"
                ));

        if (dto.getEstado() != EstadoPostventa.APROBADA
                && dto.getEstado() != EstadoPostventa.RECHAZADA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado debe ser APROBADA o RECHAZADA"
            );
        }

        if (solicitud.getEstado() == EstadoPostventa.APROBADA
                || solicitud.getEstado() == EstadoPostventa.RECHAZADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta solicitud ya fue resuelta"
            );
        }

        solicitud.setEstado(dto.getEstado());
        solicitud.setComentarioAdmin(dto.getComentarioAdmin());

        SolicitudPostventa guardada = solicitudes.save(solicitud);

        String comentario = dto.getComentarioAdmin() == null
                ? "Sin comentarios"
                : dto.getComentarioAdmin();

        notificaciones.notificar(
                solicitud.getClienteId(),
                "Tu solicitud postventa #" + id
                        + " fue " + dto.getEstado()
                        + ". Comentario: " + comentario
        );

        return guardada;
    }
}

