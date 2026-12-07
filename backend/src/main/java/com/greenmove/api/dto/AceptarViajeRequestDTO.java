package com.greenmove.api.dto;

import lombok.Data;

/**
 * Entrada de PATCH /api/viajes/{id}/aceptar. El conductor sale del token.
 */
@Data
public class AceptarViajeRequestDTO {
    private Integer idVehiculo;
}
