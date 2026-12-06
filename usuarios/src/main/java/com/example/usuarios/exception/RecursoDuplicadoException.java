/** Identifica un error del dominio para comunicarlo al cliente. */
package com.example.usuarios.exception;

/** Identifica un error del dominio para comunicarlo al cliente. */
public class RecursoDuplicadoException extends RuntimeException {

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
