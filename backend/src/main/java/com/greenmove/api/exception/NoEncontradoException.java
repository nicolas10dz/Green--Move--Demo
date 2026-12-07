package com.greenmove.api.exception;

/**
 * El recurso pedido no existe (por ejemplo, un viaje con ese id). GlobalExceptionHandler la responde con 404 y { "error": "mensaje" }.
 */
public class NoEncontradoException extends RuntimeException {
    public NoEncontradoException(String message) {
        super(message);
    }
}
