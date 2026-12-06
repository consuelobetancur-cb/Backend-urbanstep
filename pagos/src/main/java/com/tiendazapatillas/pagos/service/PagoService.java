/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.tiendazapatillas.pagos.service;

import com.tiendazapatillas.pagos.client.InventarioClient;
import com.tiendazapatillas.pagos.client.PedidoClient;
import com.tiendazapatillas.pagos.dto.PagoRequestDTO;
import com.tiendazapatillas.pagos.dto.ProductoCompraDTO;
import com.tiendazapatillas.pagos.model.Pago;
import com.tiendazapatillas.pagos.model.PagoProducto;
import com.tiendazapatillas.pagos.repository.PagoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class PagoService {

    private final PagoRepository repository;
    private final InventarioClient inventarioClient;
    private final PedidoClient pedidoClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PagoService(
            PagoRepository repository,
            InventarioClient inventarioClient,
            PedidoClient pedidoClient) {

        this.repository = repository;
        this.inventarioClient = inventarioClient;
        this.pedidoClient = pedidoClient;
    }

    /** Registra el intento de pago con los datos de la compra. */
    @Transactional
    public Pago iniciarPago(PagoRequestDTO request) {

        if (request.getPedidoId() == null ||
                request.getUsuarioId() == null) {
            throw new IllegalArgumentException(
                    "Debes indicar el pedido y el usuario");
        }

        if (repository.findByPedidoId(request.getPedidoId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un proceso de pago para este pedido");
        }

        if (request.getProductos() == null ||
                request.getProductos().isEmpty()) {
            throw new IllegalArgumentException(
                    "El pago debe contener al menos un producto");
        }

        PedidoClient.PedidoDTO pedido =
                pedidoClient.obtenerPedido(request.getPedidoId());

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no encontrado");
        }

        if (!pedido.clienteId().equals(request.getUsuarioId())) {
            throw new IllegalArgumentException(
                    "El pedido no pertenece al usuario indicado");
        }

        if (!"PENDIENTE".equals(pedido.estado())) {
            throw new IllegalArgumentException(
                    "El pedido no está pendiente de pago");
        }

        if (request.getMontoTotal() == null ||
                pedido.total() == null ||
                request.getMontoTotal().compareTo(pedido.total()) != 0) {
            throw new IllegalArgumentException(
                    "El monto no coincide con el total del pedido");
        }

        if (pedido.detalles() == null ||
                pedido.detalles().size() != request.getProductos().size()) {
            throw new IllegalArgumentException(
                    "Los productos no coinciden con el pedido");
        }

        // Comprobar que cada producto del pago esté en el pedido.
        for (ProductoCompraDTO producto : request.getProductos()) {

            if (producto.getZapatillaId() == null ||
                    producto.getTalla() == null ||
                    producto.getCantidad() == null ||
                    producto.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                        "Los datos de los productos no son válidos");
            }

            boolean coincide = pedido.detalles().stream().anyMatch(detalle ->
                    detalle.productoId().equals(producto.getZapatillaId())
                    && detalle.talla().equals(producto.getTalla())
                    && detalle.cantidad().equals(producto.getCantidad())
            );

            if (!coincide) {
                throw new IllegalArgumentException(
                        "Un producto del pago no coincide con el pedido");
            }
        }

        Pago pago = new Pago();

        pago.setPedidoId(request.getPedidoId());
        pago.setUsuarioId(request.getUsuarioId());
        pago.setMontoTotal(pedido.total());
        pago.setMetodoPago(request.getMetodoPago());
        pago.setRutFacturacion(request.getRutFacturacion());
        pago.setNombreFacturacion(request.getNombreFacturacion());
        pago.setDireccionFacturacion(request.getDireccionFacturacion());

        for (ProductoCompraDTO productoDTO : request.getProductos()) {

            PagoProducto producto = new PagoProducto();

            producto.setZapatillaId(productoDTO.getZapatillaId());
            producto.setTalla(productoDTO.getTalla());
            producto.setCantidad(productoDTO.getCantidad());
            producto.setPago(pago);

            pago.getProductos().add(producto);
        }

        return repository.save(pago);
    }

    /** Procesa el pago indicado y devuelve su resultado. */
    @Transactional
    public Pago procesarPago(Long pagoId, boolean simularExito) {

        Pago pago = repository.findById(pagoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pago no encontrado"));

        if (!"PENDIENTE".equals(pago.getEstado())) {
            throw new IllegalArgumentException(
                    "Este pago ya fue procesado anteriormente");
        }

        if (!simularExito) {
            pago.setEstado("RECHAZADO");
            pago.setComprobanteUrl(null);
            pago.setFechaProcesamiento(LocalDateTime.now());

            return repository.save(pago);
        }

        List<ProductoCompraDTO> productos = pago.getProductos()
                .stream()
                .map(producto -> {
                    ProductoCompraDTO dto = new ProductoCompraDTO();

                    dto.setZapatillaId(producto.getZapatillaId());
                    dto.setTalla(producto.getTalla());
                    dto.setCantidad(producto.getCantidad());

                    return dto;
                })
                .toList();

        // Descontar inventario antes de aprobar el pago.
        inventarioClient.descontarProductos(productos);

        pago.setEstado("APROBADO");
        pago.setComprobanteUrl(
                "http://localhost:8097/api/pagos/"
                        + pago.getId()
                        + "/comprobante/pdf"
        );
        pago.setFechaProcesamiento(LocalDateTime.now());

        Pago pagoGuardado = repository.save(pago);

        // Actualizar el pedido.
        pedidoClient.actualizarEstadoPagado(pago.getPedidoId());

        return pagoGuardado;
    }

    /** Consulta los pagos anteriores del usuario. */
    public List<Pago> obtenerHistorialUsuario(Long usuarioId) {
        return repository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    /** Consulta los pagos que coinciden con el estado recibido. */
    public List<Pago> obtenerPagosPorEstado(String estado) {
        return repository.findByEstadoOrderByFechaCreacionDesc(
                estado.toUpperCase());
    }
}
