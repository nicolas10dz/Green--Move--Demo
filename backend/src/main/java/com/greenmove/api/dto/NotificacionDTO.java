package com.greenmove.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resultado del envío de un correo por el Worker (spec 005).
 * Va en el campo "notificacion" de la respuesta de aceptar, finalizar y pagar.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionDTO {
    private boolean enviado;
    private String mensaje;
}
