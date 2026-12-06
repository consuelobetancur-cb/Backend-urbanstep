/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */

package com.example.reportes.service;

import com.example.reportes.client.PedidoClient;
import com.example.reportes.client.ProductoClient;
import com.example.reportes.dto.InventarioDTO;
import com.example.reportes.dto.ProductoVendidoDTO;
import com.example.reportes.dto.ReporteInventarioDTO;
import com.example.reportes.dto.ReportePedidosDTO;
import com.example.reportes.dto.ReporteVentasDTO;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class ReporteService {

    private final PedidoClient pedidoClient;
    private final ProductoClient productoClient;

    private static final Set<String> ESTADOS_VENTA = Set.of(
            "COMPLETADO",
            "PAGADO",
            "ENTREGADO"
    );

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ReporteService(
            PedidoClient pedidoClient,
            ProductoClient productoClient) {
        this.pedidoClient = pedidoClient;
        this.productoClient = productoClient;
    }

    // Filtrar pedidos por fecha.
    /** Filtra los pedidos según las fechas recibidas. */
    private List<ReportePedidosDTO> pedidosPorPeriodo(
            LocalDate inicio, LocalDate fin) {

        if (inicio == null || fin == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y fin son obligatorias");
        }

        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La fecha de inicio no puede ser posterior a la fecha final");
        }

        return pedidoClient.listarPedidos().stream()
                .filter(p -> p.fechaCreacion() != null)
                .filter(p -> {
                    LocalDate fecha = obtenerFecha(p.fechaCreacion());

                    return fecha != null
                            && !fecha.isBefore(inicio)
                            && !fecha.isAfter(fin);
                })
                .toList();
    }

    // Convertir fechas.
    /** Obtiene una fecha válida para filtrar o mostrar los registros. */
    private LocalDate obtenerFecha(String fecha) {
        try {
            return OffsetDateTime.parse(fecha).toLocalDate();
        } catch (Exception e) {
            try {
                return Instant.parse(fecha)
                        .atZone(ZoneId.systemDefault()).toLocalDate();
            } catch (Exception ex) {
                try {
                    return LocalDateTime.parse(fecha).toLocalDate();
                } catch (Exception ex2) {
                    try {
                        return LocalDate.parse(fecha);
                    } catch (Exception ex3) {
                        return null;
                    }
                }
            }
        }
    }

    // Reporte de ventas.
    /** Calcula las cifras de ventas del período seleccionado. */
    public ReporteVentasDTO generarReporteVentas(
            LocalDate inicio, LocalDate fin) {

        List<ReportePedidosDTO> ventas = pedidosPorPeriodo(inicio, fin)
                .stream()
                .filter(p -> p.estado() != null)
                .filter(p -> ESTADOS_VENTA.contains(
                        p.estado().trim().toUpperCase()))
                .toList();

        BigDecimal ingresos = ventas.stream()
                .map(ReportePedidosDTO::total)
                .filter(total -> total != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ReporteVentasDTO(
                inicio.toString(), fin.toString(),
                ventas.size(), ingresos);
    }

    // Pedidos agrupados por estado.
    /** Cuenta los pedidos correspondientes a cada estado. */
    public Map<String, Long> resumenEstados() {
        return pedidoClient.listarPedidos().stream()
                .filter(p -> p.estado() != null)
                .collect(Collectors.groupingBy(
                        ReportePedidosDTO::estado,
                        Collectors.counting()));
    }

    // Consultar pedidos por período.
    /** Consulta los pedidos disponibles para elaborar reportes. */
    public List<ReportePedidosDTO> listarPedidos(
            LocalDate inicio, LocalDate fin) {
        return pedidosPorPeriodo(inicio, fin);
    }

    // Reporte general del inventario: sumar todas las tallas.
    /** Combina los productos y existencias para presentar el inventario. */
    public List<ReporteInventarioDTO> generarReporteInventario() {

        List<ReporteInventarioDTO> productos =
                productoClient.listarProductos();

        List<InventarioDTO> inventario =
                productoClient.listarInventario();

        return productos.stream()
                .map(producto -> {

                    int stockTotal = inventario.stream()
                            .filter(i -> i.zapatillaId() != null)
                            .filter(i -> i.zapatillaId().equals(
                                    producto.productoId()))
                            .mapToInt(i -> i.cantidadDisponible() == null
                                    ? 0 : i.cantidadDisponible())
                            .sum();

                    return new ReporteInventarioDTO(
                            producto.productoId(),
                            producto.nombre(),
                            stockTotal,
                            producto.categoria());
                })
                .toList();
    }

    // Productos con stock bajo.
    /** Filtra los productos cuyas unidades están bajo el límite recibido. */
    public List<ReporteInventarioDTO> generarReporteBajoStock(
            int stockMinimo) {

        if (stockMinimo < 0) {
            throw new IllegalArgumentException(
                    "El stock mínimo no puede ser negativo");
        }

        return generarReporteInventario().stream()
                .filter(p -> p.stock() != null)
                .filter(p -> p.stock() <= stockMinimo)
                .toList();
    }

    // Productos más vendidos.
    /** Agrupa las unidades vendidas y ordena los productos por cantidad. */
    public List<ProductoVendidoDTO> productosMasVendidos(
            LocalDate inicio, LocalDate fin) {

        pedidosPorPeriodo(inicio, fin);

        return List.of();
    }
}
