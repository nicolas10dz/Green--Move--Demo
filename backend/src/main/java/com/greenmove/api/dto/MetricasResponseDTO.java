package com.greenmove.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * Salida "metricas" del contrato de la API (GET /api/metricas).
 */
@Data
public class MetricasResponseDTO {
    // Todos los estados, en el orden del viaje, con 0 si no hay viajes en ese estado
    private Map<String, Long> viajesPorEstado;
    // Suma de los pagos en estado pagado
    private BigDecimal ingresosTotales;
    // Promedio de las calificaciones con 2 decimales; null si ningún viaje tiene calificación
    private Double calificacionPromedio;
    private List<ViajesPorConductorDTO> viajesPorConductor;
}
