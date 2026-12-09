package com.greenmove.api.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.greenmove.api.dto.ErrorResponseDTO;

/**
 * Convierte las excepciones de los controladores en respuestas con el formato
 * { "error": "mensaje" }, igual que el filtro JWT y @RequiresRole.
 * El 401 (sin token o token inválido) lo devuelve el filtro JWT, no esta clase.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 400: datos de entrada no válidos. */
    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidacion(ValidacionException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** 400: el cuerpo JSON no se puede leer (mal formado o con tipos incorrectos). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleCuerpoInvalido(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido");
    }

    /** 400: un parámetro de la ruta o de la URL tiene un tipo incorrecto (por ejemplo, /api/viajes/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleParametroInvalido(MethodArgumentTypeMismatchException e) {
        return error(HttpStatus.BAD_REQUEST, "El parámetro " + e.getName() + " no es válido");
    }

    /** 400: falta un parámetro obligatorio de la URL (por ejemplo, GET /api/pagos sin ?idViaje=). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponseDTO> handleParametroFaltante(MissingServletRequestParameterException e) {
        return error(HttpStatus.BAD_REQUEST, "El parámetro " + e.getParameterName() + " es obligatorio");
    }

    /** 403: el usuario no puede actuar sobre ese recurso. */
    @ExceptionHandler(SinPermisoException.class)
    public ResponseEntity<ErrorResponseDTO> handleSinPermiso(SinPermisoException e) {
        return error(HttpStatus.FORBIDDEN, e.getMessage());
    }

    /** 404: el recurso no existe. */
    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoEncontrado(NoEncontradoException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** 409: estado inválido, duplicado o sin tarifa activa. */
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponseDTO> handleConflicto(ConflictoException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * 409: la base de datos rechazó el cambio por una restricción
     * (placa o correo repetido, segundo pago para el mismo viaje).
     * No se devuelve el mensaje de MySQL para no exponer detalles de la base.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleIntegridad(DataIntegrityViolationException e) {
        return error(HttpStatus.CONFLICT, "El registro ya existe o viola una restricción de la base de datos");
    }

    private ResponseEntity<ErrorResponseDTO> error(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(new ErrorResponseDTO(mensaje));
    }
}
