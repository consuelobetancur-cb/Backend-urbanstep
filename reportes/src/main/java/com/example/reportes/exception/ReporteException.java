/** Identifica un error del dominio para comunicarlo al cliente. */
package com.example.reportes.exception;

/** Identifica un error del dominio para comunicarlo al cliente. */
public class ReporteException extends RuntimeException {

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ReporteException(String mensaje) {
        super(mensaje);
    }

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ReporteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
