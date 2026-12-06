/** Identifica un error del dominio para comunicarlo al cliente. */
package com.example.usuarios.exception;

/** Identifica un error del dominio para comunicarlo al cliente. */
public class ProductoNoEncontradoException extends RuntimeException {

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ProductoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
