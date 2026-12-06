/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.example.carrito.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class CarritoResponseDTO {

    private Long id;
    private Long clienteId;
    private List<ItemCarritoResponseDTO> items;
    private BigDecimal subtotal;
    private BigDecimal iva;
    private BigDecimal descuento;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public CarritoResponseDTO() {
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el valor de cliente id. */
    public Long getClienteId() {
        return clienteId;
    }

    /** Asigna el valor de cliente id. */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /** Devuelve el valor de items. */
    public List<ItemCarritoResponseDTO> getItems() {
        return items;
    }

    /** Asigna el valor de items. */
    public void setItems(List<ItemCarritoResponseDTO> items) {
        this.items = items;
    }

    /** Devuelve el valor de subtotal. */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /** Asigna el valor de subtotal. */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    /** Devuelve el valor de iva. */
    public BigDecimal getIva() {
        return iva;
    }

    /** Asigna el valor de iva. */
    public void setIva(BigDecimal iva) {
        this.iva = iva;
    }

    /** Devuelve el valor de descuento. */
    public BigDecimal getDescuento() {
        return descuento;
    }

    /** Asigna el valor de descuento. */
    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    /** Devuelve el valor de total. */
    public BigDecimal getTotal() {
        return total;
    }

    /** Asigna el valor de total. */
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    /** Devuelve el valor de fecha creacion. */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /** Asigna el valor de fecha creacion. */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
