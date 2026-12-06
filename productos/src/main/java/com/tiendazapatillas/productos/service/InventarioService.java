/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.tiendazapatillas.productos.service;

import com.tiendazapatillas.productos.dto.DescuentoInventarioDTO;
import com.tiendazapatillas.productos.model.Inventario;
import com.tiendazapatillas.productos.model.MovimientoInventario;
import com.tiendazapatillas.productos.repository.InventarioRepository;
import com.tiendazapatillas.productos.repository.MovimientoInventarioRepository;
import com.tiendazapatillas.productos.repository.ZapatillaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final ZapatillaRepository zapatillaRepository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public InventarioService(
            InventarioRepository inventarioRepository,
            MovimientoInventarioRepository movimientoRepository,
            ZapatillaRepository zapatillaRepository) {

        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.zapatillaRepository = zapatillaRepository;
    }

    /** Registra las existencias iniciales de una zapatilla y talla. */
    public Inventario registrarProducto(Inventario inventario) {

        if (inventario.getZapatillaId() == null
                || !zapatillaRepository.existsById(
                        inventario.getZapatillaId())) {

            throw new IllegalArgumentException(
                    "No existe una zapatilla con ID: "
                            + inventario.getZapatillaId());
        }

        return inventarioRepository.save(inventario);
    }

    /** Consulta los registros actuales de inventario. */
    public List<Inventario> listarInventario() {
        return inventarioRepository.findAll();
    }

    /** Consulta las unidades disponibles para la zapatilla y talla indicadas. */
    public Inventario consultarStockPorTalla(
            Long zapatillaId,
            String talla) {

        return inventarioRepository
                .findByZapatillaIdAndTallaAndSucursal(
                        zapatillaId,
                        talla,
                        "Bodega Central")
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe stock para la zapatilla "
                                + zapatillaId
                                + " en la talla "
                                + talla));
    }

    /** Valida y guarda la entrada o salida, actualizando las existencias del registro. */
    @Transactional
    public Inventario registrarMovimiento(
            Long inventarioId,
            String tipoMovimiento,
            Integer cantidad,
            String observacion) {

        Inventario inventario = inventarioRepository.findById(inventarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Registro de inventario no encontrado"));

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }

        if (tipoMovimiento == null || tipoMovimiento.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento es obligatorio");
        }

        String tipo = tipoMovimiento.toUpperCase().trim();

        if (!tipo.equals("ENTRADA") && !tipo.equals("SALIDA")) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento debe ser ENTRADA o SALIDA");
        }

        int nuevaCantidad;

        if (tipo.equals("ENTRADA")) {
            nuevaCantidad = inventario.getCantidadDisponible() + cantidad;
        } else {
            nuevaCantidad = inventario.getCantidadDisponible() - cantidad;
        }

        if (nuevaCantidad < 0) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para realizar esta operación");
        }

        inventario.setCantidadDisponible(nuevaCantidad);

        Inventario actualizado = inventarioRepository.save(inventario);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setInventario(actualizado);
        movimiento.setTipoMovimiento(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setObservacion(observacion);

        movimientoRepository.save(movimiento);

        return actualizado;
    }

    // Descontar varios productos después de aprobar un pago
    /** Descuenta las cantidades solicitadas del inventario. */
    @Transactional
    public List<Inventario> descontarProductos(
            List<DescuentoInventarioDTO> productos) {

        if (productos == null || productos.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe enviar al menos un producto para descontar");
        }

        // Agrupar productos repetidos por zapatilla y talla
        Map<String, Integer> cantidadesAgrupadas = productos.stream()
                .peek(producto -> {
                    if (producto.getZapatillaId() == null
                            || producto.getTalla() == null
                            || producto.getTalla().isBlank()
                            || producto.getCantidad() == null
                            || producto.getCantidad() <= 0) {

                        throw new IllegalArgumentException(
                                "Los datos del producto son inválidos");
                    }
                })
                .collect(Collectors.groupingBy(
                        producto -> producto.getZapatillaId()
                                + "-" + producto.getTalla(),
                        Collectors.summingInt(DescuentoInventarioDTO::getCantidad)
                ));

        // Validar todo el stock antes de realizar descuentos
        for (Map.Entry<String, Integer> entrada
                : cantidadesAgrupadas.entrySet()) {

            String[] datos = entrada.getKey().split("-", 2);

            Long zapatillaId = Long.valueOf(datos[0]);
            String talla = datos[1];
            Integer cantidadSolicitada = entrada.getValue();

            Inventario inventario = consultarStockPorTalla(
                    zapatillaId, talla);

            if (inventario.getCantidadDisponible() < cantidadSolicitada) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para zapatilla "
                                + zapatillaId
                                + ", talla " + talla
                                + ". Disponible: "
                                + inventario.getCantidadDisponible()
                                + ", solicitado: "
                                + cantidadSolicitada);
            }
        }

        // Si todas las validaciones pasan, registrar las salidas
        List<Inventario> resultados = new java.util.ArrayList<>();

        for (Map.Entry<String, Integer> entrada
                : cantidadesAgrupadas.entrySet()) {

            String[] datos = entrada.getKey().split("-", 2);

            Long zapatillaId = Long.valueOf(datos[0]);
            String talla = datos[1];
            Integer cantidad = entrada.getValue();

            Inventario inventario = consultarStockPorTalla(
                    zapatillaId, talla);

            Inventario actualizado = registrarMovimiento(
                    inventario.getId(),
                    "SALIDA",
                    cantidad,
                    "Descuento automático por pago aprobado");

            resultados.add(actualizado);
        }

        return resultados;
    }

    /** Consulta el inventario que está por debajo de su umbral mínimo. */
    public List<Inventario> obtenerStockCritico() {
        return inventarioRepository.findInventarioCritico();
    }

    /** Consulta los registros anteriores del usuario o elemento indicado. */
    public List<MovimientoInventario> obtenerHistorial(
            Long inventarioId) {

        return movimientoRepository
                .findByInventarioIdOrderByFechaMovimientoDesc(inventarioId);
    }

    /** Consulta si hay existencias suficientes para la zapatilla y talla. */
    public List<Inventario> consultarDisponibilidad(Long zapatillaId) {
        return inventarioRepository.findByZapatillaId(zapatillaId);
    }
}
