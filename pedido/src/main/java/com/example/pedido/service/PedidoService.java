/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.example.pedido.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.pedido.client.CarritoClient;
import com.example.pedido.client.CarritoClient.CarritoDTO;
import com.example.pedido.client.CarritoClient.ItemCarritoDTO;
import com.example.pedido.client.CatalogoClient;
import com.example.pedido.client.CatalogoClient.ZapatillaDTO;
import com.example.pedido.client.UsuariosClient;
import com.example.pedido.dto.CrearPedidoDTO;
import com.example.pedido.enums.EstadoPedido;
import com.example.pedido.model.DetallePedido;
import com.example.pedido.model.Pedido;
import com.example.pedido.repository.PedidoRepository;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class PedidoService {

    private final PedidoRepository repo;
    private final NotificacionService notificaciones;
    private final CarritoClient carritoClient;
    private final CatalogoClient catalogoClient;
    private final UsuariosClient usuariosClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PedidoService(
            PedidoRepository repo,
            NotificacionService notificaciones,
            CarritoClient carritoClient,
            CatalogoClient catalogoClient,
            UsuariosClient usuariosClient) {

        this.repo = repo;
        this.notificaciones = notificaciones;
        this.carritoClient = carritoClient;
        this.catalogoClient = catalogoClient;
        this.usuariosClient = usuariosClient;
    }

    // CREAR PEDIDO
    /** Registra un nuevo elemento con los datos recibidos. */
    @Transactional
    public Pedido crear(CrearPedidoDTO dto) {

        Long clienteId = dto.getClienteId();

        if (clienteId == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes indicar el cliente"
            );
        }

        if (dto.getMetodoEnvio() == null ||
                (!dto.getMetodoEnvio().equals("DOMICILIO")
                && !dto.getMetodoEnvio().equals("RETIRO_TIENDA"))) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Método de envío inválido"
            );
        }

        BigDecimal costoEnvio = dto.getCostoEnvio();

        if (costoEnvio == null || costoEnvio.signum() < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Costo de envío inválido"
            );
        }

        if ("RETIRO_TIENDA".equals(dto.getMetodoEnvio())) {
            costoEnvio = BigDecimal.ZERO;
        }

        if ("DOMICILIO".equals(dto.getMetodoEnvio())
                && costoEnvio.signum() <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes indicar un costo de despacho válido"
            );
        }

        usuariosClient.obtenerUsuario(clienteId);

        CarritoDTO carrito = carritoClient.obtenerCarrito(clienteId);

        if (carrito == null || carrito.items() == null
                || carrito.items().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El carrito está vacío"
            );
        }

        Pedido pedido = new Pedido();
        pedido.setClienteId(clienteId);
        pedido.setCostoEnvio(costoEnvio);

        BigDecimal totalProductos = BigDecimal.ZERO;

        for (ItemCarritoDTO item : carrito.items()) {

            if (item.productoId() == null
                    || item.cantidad() == null
                    || item.cantidad() < 1
                    || item.talla() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Producto, talla o cantidad inválidos en el carrito"
                );
            }

            ZapatillaDTO zapatilla =
                catalogoClient.obtenerZapatilla(item.productoId());

            if (zapatilla == null || zapatilla.precio() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pudo obtener el precio del producto"
                );
            }

            if (zapatilla.stock() == null
                    || zapatilla.stock() < item.cantidad()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente para el producto "
                        + item.productoId()
                );
            }

            DetallePedido detalle = new DetallePedido();
            detalle.setProductoId(zapatilla.id());
            detalle.setNombreProducto(zapatilla.nombre());
            detalle.setTalla(item.talla());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(zapatilla.precio());

            pedido.agregarDetalle(detalle);

            BigDecimal subtotal = zapatilla.precio()
                .multiply(BigDecimal.valueOf(item.cantidad()));

            totalProductos = totalProductos.add(subtotal);
        }

        pedido.setTotal(totalProductos.add(costoEnvio));

        Pedido guardado = repo.save(pedido);

        notificaciones.notificar(
            clienteId,
            "Pedido #" + guardado.getId() + " creado."
        );

        return guardado;
    }

    // HISTORIAL DEL CLIENTE
    /** Devuelve los registros anteriores del cliente indicado. */
    public List<Pedido> historial(Long clienteId) {
        return repo.findByClienteIdOrderByFechaCreacionDesc(clienteId);
    }

    // VALIDAR QUE EL PEDIDO PERTENEZCA AL CLIENTE
    /** Busca el pedido y comprueba que pertenezca al cliente indicado. */
    public Pedido obtenerDeCliente(Long pedidoId, Long clienteId) {

        Pedido pedido = obtener(pedidoId);

        if (!pedido.getClienteId().equals(clienteId)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El pedido no pertenece a este cliente"
            );
        }

        return pedido;
    }

    // OBTENER PEDIDO POR ID
    /** Consulta el elemento correspondiente al identificador recibido. */
    public Pedido obtener(Long id) {
        return repo.findById(id).orElseThrow(
            () -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Pedido no encontrado"
            )
        );
    }

    // LISTAR PEDIDOS ADMIN
    /** Consulta los registros disponibles para administración. */
    public List<Pedido> listarAdmin(
            EstadoPedido estado,
            Long clienteId,
            LocalDateTime desde,
            LocalDateTime hasta) {

        return repo.findAll().stream()
            .filter(p -> estado == null || p.getEstado() == estado)
            .filter(p -> clienteId == null
                    || p.getClienteId().equals(clienteId))
            .filter(p -> desde == null
                    || !p.getFechaCreacion().isBefore(desde))
            .filter(p -> hasta == null
                    || !p.getFechaCreacion().isAfter(hasta))
            .toList();
    }

    // ACTUALIZAR ESTADO DEL PEDIDO
    /** Guarda el nuevo estado del registro indicado. */
    @Transactional
    public Pedido actualizarEstado(Long id, EstadoPedido nuevoEstado) {

        Pedido pedido = obtener(id);

        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede cambiar un pedido cancelado"
            );
        }

        pedido.setEstado(nuevoEstado);

        if (nuevoEstado == EstadoPedido.ENTREGADO) {
            pedido.setFechaEntrega(LocalDateTime.now());
        }

        Pedido guardado = repo.save(pedido);

        notificaciones.notificar(
            pedido.getClienteId(),
            "El estado de tu pedido #" + id
                + " cambió a " + nuevoEstado
        );

        return guardado;
    }

    // CANCELAR PEDIDO
    /** Solicita la cancelación del registro indicado. */
    @Transactional
    public Pedido cancelar(Long id, Long clienteId) {

        Pedido pedido = obtenerDeCliente(id, clienteId);

        if (!(pedido.getEstado() == EstadoPedido.PENDIENTE
                || pedido.getEstado() == EstadoPedido.PAGADO
                || pedido.getEstado() == EstadoPedido.EN_PREPARACION)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo puedes cancelar pedidos pendientes o en preparación"
            );
        }

        pedido.setEstado(EstadoPedido.CANCELADO);

        Pedido guardado = repo.save(pedido);

        notificaciones.notificar(
            clienteId,
            "Tu pedido #" + id + " fue cancelado."
        );

        return guardado;
    }
}
