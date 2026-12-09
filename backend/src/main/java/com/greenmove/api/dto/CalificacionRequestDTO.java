package com.greenmove.api.dto;

import lombok.Data;

/**
 * Entrada de POST /api/viajes/{id}/calificacion. El comentario es opcional.
 */
@Data
public class CalificacionRequestDTO {
    private Integer calificacion;
    private String comentario;
}
