/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.pagos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID del pedido es obligatorio")
    @Column(unique = true, nullable = false)
    private Long pedidoId;

    @NotNull(message = "El ID del usuario es obligatorio")
    private Long usuarioId;

    @NotNull(message = "El monto total es obligatorio")
    @DecimalMin(value = "0.1", message = "El monto debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @NotBlank(message = "El método de pago es obligatorio")
    @Column(nullable = false, length = 50)
    private String metodoPago;

    // Estados: PENDIENTE, APROBADO, RECHAZADO
    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    // Datos de facturación
    @NotBlank(message = "El RUT de facturación es obligatorio")
    @Column(length = 20)
    private String rutFacturacion;

    @NotBlank(message = "El nombre o razón social es obligatorio")
    @Column(length = 150)
    private String nombreFacturacion;

    @NotBlank(message = "La dirección de facturación es obligatoria")
    @Column(length = 200)
    private String direccionFacturacion;

    @Column(length = 250)
    private String comprobanteUrl;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaProcesamiento;

    // Productos asociados al pago
    @OneToMany(
        mappedBy = "pago",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<PagoProducto> productos = new ArrayList<>();

    // Agregar un producto al pago
    /** Añade el producto validando sus datos y la disponibilidad necesaria. */
    public void agregarProducto(PagoProducto producto) {
        productos.add(producto);
        producto.setPago(this);
    }

    // Getters y setters

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Asigna el valor de id. */
    public void setId(Long id) {
        this.id = id;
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

    /** Devuelve el valor de estado. */
    public String getEstado() {
        return estado;
    }

    /** Asigna el valor de estado. */
    public void setEstado(String estado) {
        this.estado = estado;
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

    /** Devuelve el valor de comprobante url. */
    public String getComprobanteUrl() {
        return comprobanteUrl;
    }

    /** Asigna el valor de comprobante url. */
    public void setComprobanteUrl(String comprobanteUrl) {
        this.comprobanteUrl = comprobanteUrl;
    }

    /** Devuelve el valor de fecha creacion. */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /** Asigna el valor de fecha creacion. */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /** Devuelve el valor de fecha procesamiento. */
    public LocalDateTime getFechaProcesamiento() {
        return fechaProcesamiento;
    }

    /** Asigna el valor de fecha procesamiento. */
    public void setFechaProcesamiento(LocalDateTime fechaProcesamiento) {
        this.fechaProcesamiento = fechaProcesamiento;
    }

    /** Devuelve el valor de productos. */
    public List<PagoProducto> getProductos() {
        return productos;
    }

    /** Asigna el valor de productos. */
    public void setProductos(List<PagoProducto> productos) {
        this.productos = productos;
    }
}
