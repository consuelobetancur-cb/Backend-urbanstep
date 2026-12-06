/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */

package com.example.carrito.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Datos inválidos o stock insuficiente
    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(
            IllegalArgumentException ex) {

        String mensaje = ex.getMessage();

        if (mensaje != null
                && mensaje.startsWith("Stock insuficiente")) {
            return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(mensaje);
        }

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(mensaje);
    }

    // Estado inválido o error al consultar otro microservicio
    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalStateException(
            IllegalStateException ex) {

        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(ex.getMessage());
    }

    // Mantener el 404 para recursos que no existen
    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(
            RuntimeException ex) {

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ex.getMessage());
    }
}
