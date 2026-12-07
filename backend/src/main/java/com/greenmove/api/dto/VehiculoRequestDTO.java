package com.greenmove.api.dto;

import lombok.Data;

/**
 * Entrada de POST /api/vehiculos. El conductor sale del token, no del JSON.
 */
@Data
public class VehiculoRequestDTO {
    private String placa;
    private String marca;
    private String modelo;
    private String color;
}
