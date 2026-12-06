/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
package com.tiendazapatillas.resenas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        HttpStatus estado = ex.getMessage().contains("no encontrad") 
                ? HttpStatus.NOT_FOUND 
                : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(estado).body(Map.of("error", ex.getMessage()));
    }

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> manejarServicioNoDisponible(
            IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", ex.getMessage()));
    }

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Los datos no son válidos");

        return ResponseEntity.badRequest().body(Map.of("error", mensaje));
    }
}
