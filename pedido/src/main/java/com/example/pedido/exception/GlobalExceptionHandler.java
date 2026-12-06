/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
package com.example.pedido.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> manejarRuntimeException(
            RuntimeException ex) {

        Map<String, Object> respuesta = Map.of(
                "fecha", LocalDateTime.now().toString(),
                "estado", HttpStatus.BAD_REQUEST.value(),
                "error", "Error en la solicitud",
                "mensaje", ex.getMessage() != null
                        ? ex.getMessage()
                        : "Ha ocurrido un error"
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarException(
            Exception ex) {

        Map<String, Object> respuesta = Map.of(
                "fecha", LocalDateTime.now().toString(),
                "estado", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "error", "Error interno del servidor",
                "mensaje", "Ocurrió un error inesperado"
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(respuesta);
    }
}
