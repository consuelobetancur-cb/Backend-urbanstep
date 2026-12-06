/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.example.carrito.service;

import com.example.carrito.client.CatalogoClient;
import com.example.carrito.client.InventarioClient;
import com.example.carrito.client.UsuarioClient;
import com.example.carrito.dto.*;
import com.example.carrito.model.Carrito;
import com.example.carrito.model.ItemCarrito;
import com.example.carrito.repository.CarritoRepository;
import com.example.carrito.repository.ItemCarritoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
@Transactional
public class CarritoServiceImpl implements CarritoService {

    private final CarritoRepository carritoRepository;
    private final ItemCarritoRepository itemCarritoRepository;
    private final CatalogoClient catalogoClient;
    private final InventarioClient inventarioClient;
    private final UsuarioClient usuarioClient;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public CarritoServiceImpl(
            CarritoRepository carritoRepository,
            ItemCarritoRepository itemCarritoRepository,
            CatalogoClient catalogoClient,
            InventarioClient inventarioClient,
            UsuarioClient usuarioClient) {

        this.carritoRepository = carritoRepository;
        this.itemCarritoRepository = itemCarritoRepository;
        this.catalogoClient = catalogoClient;
        this.inventarioClient = inventarioClient;
        this.usuarioClient = usuarioClient;
    }

    // Agregar producto validando usuario, catálogo e inventario
    /** Añade el producto validando sus datos y la disponibilidad necesaria. */
    @Override
    public CarritoResponseDTO agregarProducto(
            Long clienteId,
            ItemCarritoRequestDTO request) {

        validarUsuario(clienteId);

        if (request == null) {
            throw new IllegalArgumentException(
                "Los datos del producto son obligatorios");
        }

        if (request.getProductoId() == null) {
            throw new IllegalArgumentException(
                "El ID del producto es obligatorio");
        }

        if (request.getTalla() == null
                || request.getTalla().isBlank()) {
            throw new IllegalArgumentException(
                "La talla es obligatoria");
        }

        if (request.getCantidad() == null
                || request.getCantidad() <= 0) {
            throw new IllegalArgumentException(
                "La cantidad debe ser mayor que cero");
        }

        // Consultar primero el catálogo
        ProductoDTO producto;

        try {
            producto = catalogoClient.obtenerProducto(
                request.getProductoId());
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException(
                "No existe el producto con ID "
                + request.getProductoId());
        } catch (RestClientException e) {
            throw new IllegalStateException(
                "No fue posible comunicarse con ms-productos",
                e);
        }

        if (producto == null || producto.getPrecio() == null) {
            throw new IllegalArgumentException(
                "Producto no disponible en catálogo");
        }

        // Buscar o crear el carrito solo después de validar
        // usuario y producto
        Carrito carrito = obtenerOCrearCarrito(clienteId);

        // Buscar si el producto con la misma talla ya existe
        ItemCarrito itemExistente = carrito.getItems()
            .stream()
            .filter(item ->
                item.getProductoId().equals(request.getProductoId())
                && item.getTalla().equals(request.getTalla()))
            .findFirst()
            .orElse(null);

        int cantidadFinal = request.getCantidad();

        if (itemExistente != null) {
            cantidadFinal += itemExistente.getCantidad();
        }

        // Validar la cantidad total contra el stock
        validarStock(
            request.getProductoId(),
            request.getTalla(),
            cantidadFinal);

        if (itemExistente != null) {
            itemExistente.setCantidad(cantidadFinal);
        } else {
            ItemCarrito nuevoItem = new ItemCarrito();

            nuevoItem.setProductoId(producto.getId());
            nuevoItem.setNombreProducto(producto.getNombre());
            nuevoItem.setTalla(request.getTalla());
            nuevoItem.setCantidad(request.getCantidad());
            nuevoItem.setPrecioUnitario(producto.getPrecio());
            nuevoItem.setCarrito(carrito);

            carrito.getItems().add(nuevoItem);
        }

        carritoRepository.save(carrito);

        return convertirCarritoDTO(carrito);
    }

    // Consultar el carrito de un usuario
    /** Devuelve el carrito del cliente o una vista vacía si todavía no existe. */
    @Override
    @Transactional(readOnly = true)
    public CarritoResponseDTO obtenerCarrito(Long clienteId) {

        validarUsuario(clienteId);

        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseGet(() -> {
                // Consultar un carrito inexistente devuelve una vista vacía, sin escribir en la base de datos.
                Carrito vacio = new Carrito();
                vacio.setClienteId(clienteId);
                vacio.setFechaCreacion(java.time.LocalDateTime.now());
                return vacio;
            });

        return convertirCarritoDTO(carrito);
    }

    // Eliminar un producto del carrito
    /** Retira el producto indicado del carrito del cliente. */
    @Override
    public void eliminarProducto(Long clienteId, Long itemId) {

        validarUsuario(clienteId);

        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseThrow(() ->
                new RuntimeException("Carrito no encontrado"));

        ItemCarrito item = itemCarritoRepository
            .findByIdAndCarritoId(itemId, carrito.getId())
            .orElseThrow(() ->
                new RuntimeException(
                    "Producto no encontrado en el carrito"));

        carrito.getItems().remove(item);
        itemCarritoRepository.delete(item);
        carritoRepository.save(carrito);
    }

    // Actualizar cantidad validando el stock
    /** Actualiza las unidades del producto indicado. */
    @Override
    public CarritoResponseDTO actualizarCantidad(
            Long clienteId,
            Long itemId,
            ActualizarCantidadDTO request) {

        validarUsuario(clienteId);

        if (request == null
                || request.getCantidad() == null
                || request.getCantidad() <= 0) {
            throw new IllegalArgumentException(
                "La cantidad debe ser mayor que cero");
        }

        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseThrow(() ->
                new RuntimeException("Carrito no encontrado"));

        ItemCarrito item = itemCarritoRepository
            .findByIdAndCarritoId(itemId, carrito.getId())
            .orElseThrow(() ->
                new RuntimeException(
                    "Producto no encontrado en el carrito"));

        validarStock(
            item.getProductoId(),
            item.getTalla(),
            request.getCantidad());

        item.setCantidad(request.getCantidad());
        itemCarritoRepository.save(item);

        return convertirCarritoDTO(carrito);
    }

    // Cambiar la talla validando el stock de la nueva talla
    /** Cambia la talla del producto indicado. */
    @Override
    public CarritoResponseDTO actualizarTalla(
            Long clienteId,
            Long itemId,
            ActualizarTallaDTO request) {

        validarUsuario(clienteId);

        if (request == null
                || request.getTalla() == null
                || request.getTalla().isBlank()) {
            throw new IllegalArgumentException(
                "La talla es obligatoria");
        }

        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseThrow(() ->
                new RuntimeException("Carrito no encontrado"));

        ItemCarrito item = itemCarritoRepository
            .findByIdAndCarritoId(itemId, carrito.getId())
            .orElseThrow(() ->
                new RuntimeException(
                    "Producto no encontrado en el carrito"));

        validarStock(
            item.getProductoId(),
            request.getTalla(),
            item.getCantidad());

        item.setTalla(request.getTalla());
        itemCarritoRepository.save(item);

        return convertirCarritoDTO(carrito);
    }

    // Vaciar todos los productos del carrito
    /** Solicita confirmación antes de eliminar todos los productos del carrito. */
    @Override
    public void vaciarCarrito(Long clienteId) {

        validarUsuario(clienteId);

        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseThrow(() ->
                new RuntimeException("Carrito no encontrado"));

        // Eliminar también los registros de los items
        // para evitar que queden filas huérfanas
        itemCarritoRepository.deleteAll(
            List.copyOf(carrito.getItems()));

        carrito.getItems().clear();
        carritoRepository.save(carrito);
    }

    // Validar que el usuario exista en ms-usuarios
    /** Comprueba que el cliente indicado exista en el servicio de usuarios. */
    private void validarUsuario(Long clienteId) {

        if (clienteId == null || clienteId <= 0) {
            throw new IllegalArgumentException(
                "El ID del cliente no es válido");
        }

        try {
            Object usuario = usuarioClient.obtenerUsuario(clienteId);

            if (usuario == null) {
                throw new IllegalArgumentException(
                    "No existe el usuario con ID " + clienteId);
            }

        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException(
                "No existe el usuario con ID " + clienteId);

        } catch (RestClientException e) {
            throw new IllegalStateException(
                "No fue posible comunicarse con ms-usuarios",
                e);
        }
    }

    // Buscar un carrito existente o crear uno nuevo
    /** Busca el carrito del cliente y lo crea únicamente si es necesario. */
    private Carrito obtenerOCrearCarrito(Long clienteId) {

        return carritoRepository.findByClienteId(clienteId)
            .orElseGet(() -> {
                Carrito nuevoCarrito = new Carrito();
                nuevoCarrito.setClienteId(clienteId);

                return carritoRepository.save(nuevoCarrito);
            });
    }

    // Consultar inventario y comprobar las unidades disponibles
    /** Comprueba que el inventario permita la cantidad solicitada para esa talla. */
    private void validarStock(
            Long productoId,
            String talla,
            Integer cantidadSolicitada) {

        InventarioDTO inventario;

        try {
            inventario = inventarioClient.consultarStock(
                productoId,
                talla);

        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException(
                "No existe inventario para el producto "
                + productoId + " en la talla " + talla);

        } catch (RestClientException e) {
            throw new IllegalStateException(
                "No fue posible consultar el inventario del producto "
                + productoId + ", talla " + talla,
                e);
        }

        if (inventario == null
                || inventario.getCantidadDisponible() == null) {
            throw new IllegalStateException(
                "El inventario no devolvió una cantidad válida");
        }

        Integer stockDisponible =
            inventario.getCantidadDisponible();

        System.out.println(
            "Stock recibido desde ms-productos: "
            + stockDisponible);

        if (cantidadSolicitada > stockDisponible) {
            throw new IllegalArgumentException(
                "Stock insuficiente para la talla "
                + talla
                + ". Cantidad solicitada: "
                + cantidadSolicitada
                + ". Unidades disponibles: "
                + stockDisponible);
        }
    }

    // Convertir la entidad Carrito a DTO
    /** Convierte el carrito a respuesta y calcula sus importes. */
    private CarritoResponseDTO convertirCarritoDTO(Carrito carrito) {

        CarritoResponseDTO response = new CarritoResponseDTO();

        response.setId(carrito.getId());
        response.setClienteId(carrito.getClienteId());
        response.setFechaCreacion(carrito.getFechaCreacion());

        List<ItemCarritoResponseDTO> itemsDTO =
            carrito.getItems()
                .stream()
                .map(this::convertirItemDTO)
                .toList();

        response.setItems(itemsDTO);

        BigDecimal subtotal = itemsDTO.stream()
            .map(ItemCarritoResponseDTO::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        response.setSubtotal(subtotal);
        response.setIva(BigDecimal.ZERO);
        response.setDescuento(BigDecimal.ZERO);
        response.setTotal(subtotal);

        return response;
    }

    // Convertir la entidad ItemCarrito a DTO
    /** Convierte el producto del carrito y calcula su subtotal. */
    private ItemCarritoResponseDTO convertirItemDTO(
            ItemCarrito item) {

        ItemCarritoResponseDTO response =
            new ItemCarritoResponseDTO();

        response.setId(item.getId());
        response.setProductoId(item.getProductoId());
        response.setNombreProducto(item.getNombreProducto());
        response.setTalla(item.getTalla());
        response.setCantidad(item.getCantidad());
        response.setPrecioUnitario(item.getPrecioUnitario());

        BigDecimal subtotal = item.getPrecioUnitario()
            .multiply(BigDecimal.valueOf(item.getCantidad()));

        response.setSubtotal(subtotal);

        return response;
    }
}
