package com.greenmove.api.dto;

import java.math.BigDecimal;

import lombok.Data;

/**
 * Entrada de POST /api/tarifas y PUT /api/tarifas/{id}.
 */
@Data
public class TarifaRequestDTO {
    private String nombre;
    private BigDecimal tarifaBase;
    private BigDecimal valorKm;
    private BigDecimal tarifaMinima;
}
