package com.greenmove.api.exception;

/**
 * El usuario no puede hacer esa acción sobre ese recurso (por ejemplo, un viaje de otro pasajero). GlobalExceptionHandler la responde con 403 y { "error": "mensaje" }.
 */
public class SinPermisoException extends RuntimeException {
    public SinPermisoException(String message) {
        super(message);
    }
}
