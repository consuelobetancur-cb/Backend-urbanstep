/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
package com.example.reportes.exception;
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
    @ExceptionHandler(ReporteException.class)
    public ResponseEntity<Map<String, Object>> manejarReporte(
            ReporteException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "fecha", LocalDateTime.now().toString(),
                        "error", "Error al generar el reporte",
                        "mensaje", ex.getMessage()
                ));
    }

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarArgumento(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error", "Solicitud inválida",
                        "mensaje", ex.getMessage()
                ));
    }
}
