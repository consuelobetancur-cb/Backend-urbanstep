/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */

package com.tiendazapatillas.pagos.dto;

/** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
public class ProductoCompraDTO {

    private Long zapatillaId;
    private String talla;
    private Integer cantidad;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ProductoCompraDTO() {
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
}
