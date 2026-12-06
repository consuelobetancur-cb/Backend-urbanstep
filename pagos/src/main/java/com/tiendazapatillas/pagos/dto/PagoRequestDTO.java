/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.tiendazapatillas.pagos.dto;

import java.math.BigDecimal;
import java.util.List;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class PagoRequestDTO {

    private Long pedidoId;
    private Long usuarioId;
    private BigDecimal montoTotal;
    private String metodoPago;
    private String rutFacturacion;
    private String nombreFacturacion;
    private String direccionFacturacion;
    private List<ProductoCompraDTO> productos;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PagoRequestDTO() {
    }

    /** Devuelve el valor de pedido id. */
    public Long getPedidoId() {
        return pedidoId;
    }

    /** Asigna el valor de pedido id. */
    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    /** Devuelve el valor de usuario id. */
    public Long getUsuarioId() {
        return usuarioId;
    }

    /** Asigna el valor de usuario id. */
    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    /** Devuelve el valor de monto total. */
    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    /** Asigna el valor de monto total. */
    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }

    /** Devuelve el valor de metodo pago. */
    public String getMetodoPago() {
        return metodoPago;
    }

    /** Asigna el valor de metodo pago. */
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    /** Devuelve el valor de rut facturacion. */
    public String getRutFacturacion() {
        return rutFacturacion;
    }

    /** Asigna el valor de rut facturacion. */
    public void setRutFacturacion(String rutFacturacion) {
        this.rutFacturacion = rutFacturacion;
    }

    /** Devuelve el valor de nombre facturacion. */
    public String getNombreFacturacion() {
        return nombreFacturacion;
    }

    /** Asigna el valor de nombre facturacion. */
    public void setNombreFacturacion(String nombreFacturacion) {
        this.nombreFacturacion = nombreFacturacion;
    }

    /** Devuelve el valor de direccion facturacion. */
    public String getDireccionFacturacion() {
        return direccionFacturacion;
    }

    /** Asigna el valor de direccion facturacion. */
    public void setDireccionFacturacion(String direccionFacturacion) {
        this.direccionFacturacion = direccionFacturacion;
    }

    /** Devuelve el valor de productos. */
    public List<ProductoCompraDTO> getProductos() {
        return productos;
    }

    /** Asigna el valor de productos. */
    public void setProductos(List<ProductoCompraDTO> productos) {
        this.productos = productos;
    }
}
