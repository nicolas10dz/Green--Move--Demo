package com.greenmove.api.exception;

/**
 * La acción choca con el estado actual (estado de viaje inválido, duplicado, sin tarifa activa). GlobalExceptionHandler la responde con 409 y { "error": "mensaje" }.
 */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String message) {
        super(message);
    }
}
