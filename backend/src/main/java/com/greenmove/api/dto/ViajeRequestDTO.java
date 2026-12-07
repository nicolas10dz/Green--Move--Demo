package com.greenmove.api.dto;

import java.math.BigDecimal;

import lombok.Data;

/**
 * Entrada de POST /api/viajes. El pasajero sale del token y la tarifa es la activa.
 */
@Data
public class ViajeRequestDTO {
    private String origen;
    private String destino;
    private BigDecimal distanciaKm;
}
