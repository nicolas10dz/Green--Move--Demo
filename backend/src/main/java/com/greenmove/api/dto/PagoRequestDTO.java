package com.greenmove.api.dto;

import lombok.Data;

/**
 * Entrada de POST /api/pagos. El monto no se envía: es el precio del viaje.
 */
@Data
public class PagoRequestDTO {
    private Integer idViaje;
    private String metodo;
}
