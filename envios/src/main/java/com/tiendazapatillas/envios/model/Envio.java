/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.tiendazapatillas.envios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "envios")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID del pedido es obligatorio")
    @Column(unique = true, nullable = false)
    private Long pedidoId;

    // "DOMICILIO" o "RETIRO_TIENDA"
    @NotBlank(message = "El método de envío es obligatorio")
    @Column(nullable = false, length = 50)
    private String metodoEnvio;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(length = 250)
    private String direccionCompleta;

    @Column(length = 250)
    private String referencias;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costo;

    @Column(length = 100)
    private String courier; // Ej: Chilexpress, Starken

    @Column(length = 100)
    private String trackingNumber;

    // Estados: PREPARACION, DESPACHADO, EN_TRANSITO, ENTREGADO, FALLIDO
    @Column(nullable = false, length = 50)
    private String estado = "PREPARACION";

    @Column(columnDefinition = "TEXT")
    private String incidencias;

    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    
    /** Devuelve el valor de id. */
    public Long getId() { return id; }
    /** Asigna el valor de id. */
    public void setId(Long id) { this.id = id; }
    /** Devuelve el valor de pedido id. */
    public Long getPedidoId() { return pedidoId; }
    /** Asigna el valor de pedido id. */
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }
    /** Devuelve el valor de metodo envio. */
    public String getMetodoEnvio() { return metodoEnvio; }
    /** Asigna el valor de metodo envio. */
    public void setMetodoEnvio(String metodoEnvio) { this.metodoEnvio = metodoEnvio; }
    /** Devuelve el valor de region. */
    public String getRegion() { return region; }
    /** Asigna el valor de region. */
    public void setRegion(String region) { this.region = region; }
    /** Devuelve el valor de comuna. */
    public String getComuna() { return comuna; }
    /** Asigna el valor de comuna. */
    public void setComuna(String comuna) { this.comuna = comuna; }
    /** Devuelve el valor de direccion completa. */
    public String getDireccionCompleta() { return direccionCompleta; }
    /** Asigna el valor de direccion completa. */
    public void setDireccionCompleta(String direccionCompleta) { this.direccionCompleta = direccionCompleta; }
    /** Devuelve el valor de referencias. */
    public String getReferencias() { return referencias; }
    /** Asigna el valor de referencias. */
    public void setReferencias(String referencias) { this.referencias = referencias; }
    /** Devuelve el valor de costo. */
    public BigDecimal getCosto() { return costo; }
    /** Asigna el valor de costo. */
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    /** Devuelve el valor de courier. */
    public String getCourier() { return courier; }
    /** Asigna el valor de courier. */
    public void setCourier(String courier) { this.courier = courier; }
    /** Devuelve el valor de tracking number. */
    public String getTrackingNumber() { return trackingNumber; }
    /** Asigna el valor de tracking number. */
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    /** Devuelve el valor de estado. */
    public String getEstado() { return estado; }
    /** Asigna el valor de estado. */
    public void setEstado(String estado) { this.estado = estado; }
    /** Devuelve el valor de incidencias. */
    public String getIncidencias() { return incidencias; }
    /** Asigna el valor de incidencias. */
    public void setIncidencias(String incidencias) { this.incidencias = incidencias; }
    /** Devuelve el valor de fecha actualizacion. */
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    /** Asigna el valor de fecha actualizacion. */
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
