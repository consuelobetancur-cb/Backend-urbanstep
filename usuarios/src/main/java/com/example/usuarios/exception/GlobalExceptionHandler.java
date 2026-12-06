/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
package com.example.usuarios.exception;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Convierte errores de validación y negocio en respuestas HTTP comprensibles. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Devuelve un error cuando el usuario solicitado no existe. */
    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> usuarioNoEncontrado(
            UsuarioNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** Devuelve un error cuando el favorito solicitado no existe. */
    @ExceptionHandler(FavoritoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> favoritoNoEncontrado(
            FavoritoNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** Devuelve un error cuando el producto solicitado no existe. */
    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> productoNoEncontrado(
            ProductoNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** Comunica que el registro ya existe y no puede duplicarse. */
    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<Map<String, String>> recursoDuplicado(
            RecursoDuplicadoException ex) {
        return responder(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** Devuelve un error de autenticación sin revelar cuál credencial falló. */
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, String>> credencialesInvalidas(
            CredencialesInvalidasException ex) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    /** Devuelve un error de solicitud cuando los datos no cumplen las reglas de negocio. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumentoInvalido(
            IllegalArgumentException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** Devuelve los mensajes de los campos que incumplen las validaciones. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacionInvalida(
            MethodArgumentNotValidException ex) {

        String mensaje = ex.getBindingResult().getFieldErrors()
            .stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .findFirst()
            .orElse("Los datos enviados no son válidos");

        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    /** Comunica que un parámetro recibido no tiene el tipo esperado. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> tipoIncorrecto(
            MethodArgumentTypeMismatchException ex) {
        return responder(
            HttpStatus.BAD_REQUEST,
            "El formato de uno de los parámetros es incorrecto"
        );
    }

    /** Comunica que el cuerpo JSON no puede interpretarse. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonIncorrecto(
            HttpMessageNotReadableException ex) {
        return responder(
            HttpStatus.BAD_REQUEST,
            "El cuerpo JSON está vacío o tiene un formato incorrecto"
        );
    }

    /** Comunica que los datos no pueden guardarse por una restricción de la base de datos. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflictoBaseDatos(
            DataIntegrityViolationException ex) {
        return responder(
            HttpStatus.CONFLICT,
            "Los datos entran en conflicto con una restricción"
        );
    }

    /** Convierte el error recibido en una respuesta HTTP con un mensaje útil. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> errorInterno(Exception ex) {
        return responder(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocurrió un error interno en el servidor"
        );
    }

    /** Devuelve la respuesta correspondiente a la operación recibida. */
    private ResponseEntity<Map<String, String>> responder(
            HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado)
            .body(Map.of("error", mensaje));
    }
}
