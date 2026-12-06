/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.example.reportes.controller;


import com.example.reportes.dto.ProductoVendidoDTO;
import com.example.reportes.dto.ReporteInventarioDTO;
import com.example.reportes.dto.ReportePedidosDTO;
import com.example.reportes.dto.ReporteVentasDTO;
import com.example.reportes.service.ReporteService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    // http://localhost:8089/swagger-ui/index.html

    // Reporte de ventas por período
    /** Devuelve el resumen de ventas del período indicado. */
    @GetMapping("/ventas")
    public ReporteVentasDTO reporteVentas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return reporteService.generarReporteVentas(inicio, fin);
    }

    // Cantidad de pedidos agrupados por estado
    /** Devuelve la cantidad de pedidos agrupada por estado. */
    @GetMapping("/estados-pedidos")
    public Map<String, Long> reporteEstadosPedidos() {
        return reporteService.resumenEstados();
    }

    // Consultar pedidos por período
    /** Devuelve los pedidos del período indicado. */
    @GetMapping("/pedidos")
    public List<ReportePedidosDTO> reportePedidos(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return reporteService.listarPedidos(inicio, fin);
    }

    //Reporte general de inventario
    /** Devuelve el resumen actual de existencias. */
    @GetMapping("/inventario")
    public List<ReporteInventarioDTO> reporteInventario() {
        return reporteService.generarReporteInventario();
    }

    // Reporte de productos con bajo stock
    /** Devuelve los productos con pocas unidades disponibles. */
    @GetMapping("/bajo-stock")
    public List<ReporteInventarioDTO> reporteBajoStock(
            @RequestParam(defaultValue = "5") int minimo) {

        return reporteService.generarReporteBajoStock(minimo);
    }

    // Productos más vendidos
    /** Devuelve los productos ordenados por sus unidades vendidas. */
    @GetMapping("/productos-mas-vendidos")
    public List<ProductoVendidoDTO> reporteProductosMasVendidos(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return reporteService.productosMasVendidos(inicio, fin);
    }
}
