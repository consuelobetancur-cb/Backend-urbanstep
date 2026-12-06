/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */

package com.tiendazapatillas.productos.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Manejar errores de validación: @NotBlank, @Min, @NotNull, etc.
    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errores.put(
                error.getField(),
                error.getDefaultMessage()
            );
        });

        // Errores de validaciones a nivel de clase, como el rango de fechas
        ex.getBindingResult().getGlobalErrors().forEach(error -> {
            errores.put("validacion", error.getDefaultMessage());
        });

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errores);
    }

    // Manejar errores de argumentos y reglas de negocio
    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    // Manejar errores por restricciones de la base de datos
    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrity(
            DataIntegrityViolationException ex) {

        Map<String, String> error = new HashMap<>();

        error.put(
            "error",
            "No se pudo guardar el registro. Verifica que no existan "
            + "datos duplicados y que se cumplan las restricciones."
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }
}
