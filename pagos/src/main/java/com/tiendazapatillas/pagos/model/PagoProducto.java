/** Representa los datos del dominio y sus relaciones con la base de datos. */

package com.tiendazapatillas.pagos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(name = "pago_productos")
public class PagoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long zapatillaId;

    @Column(nullable = false)
    private String talla;

    @Column(nullable = false)
    private Integer cantidad;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pago_id", nullable = false)
    private Pago pago;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public PagoProducto() {
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Devuelve el valor de zapatilla id. */
    public Long getZapatillaId() {
        return zapatillaId;
    }

    /** Asigna el valor de zapatilla id. */
    public void setZapatillaId(Long zapatillaId) {
        this.zapatillaId = zapatillaId;
    }

    /** Devuelve el valor de talla. */
    public String getTalla() {
        return talla;
    }

    /** Asigna el valor de talla. */
    public void setTalla(String talla) {
        this.talla = talla;
    }

    /** Devuelve el valor de cantidad. */
    public Integer getCantidad() {
        return cantidad;
    }

    /** Asigna el valor de cantidad. */
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    /** Devuelve el valor de pago. */
    public Pago getPago() {
        return pago;
    }

    /** Asigna el valor de pago. */
    public void setPago(Pago pago) {
        this.pago = pago;
    }
}
