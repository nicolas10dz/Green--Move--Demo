package com.greenmove.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Un elemento de "viajesPorConductor" en GET /api/metricas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViajesPorConductorDTO {
    private Integer idConductor;
    private String nombre;
    private Long viajes;
}
