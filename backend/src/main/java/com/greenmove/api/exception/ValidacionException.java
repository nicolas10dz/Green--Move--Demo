package com.greenmove.api.exception;

/**
 * Datos de entrada no válidos (por ejemplo, distancia de 0 o calificación fuera de 1 a 5). GlobalExceptionHandler la responde con 400 y { "error": "mensaje" }.
 */
public class ValidacionException extends RuntimeException {
    public ValidacionException(String message) {
        super(message);
    }
}
