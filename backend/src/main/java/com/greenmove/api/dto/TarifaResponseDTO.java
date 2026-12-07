package com.greenmove.api.dto;

import java.math.BigDecimal;

import com.greenmove.api.entity.Tarifa;

import lombok.Data;

/**
 * Salida "tarifa" del contrato de la API.
 */
@Data
public class TarifaResponseDTO {
    private Integer idTarifa;
    private String nombre;
    private BigDecimal tarifaBase;
    private BigDecimal valorKm;
    private BigDecimal tarifaMinima;
    private Boolean activa;

    public static TarifaResponseDTO from(Tarifa tarifa) {
        TarifaResponseDTO dto = new TarifaResponseDTO();
        dto.setIdTarifa(tarifa.getIdTarifa());
        dto.setNombre(tarifa.getNombre());
        dto.setTarifaBase(tarifa.getTarifaBase());
        dto.setValorKm(tarifa.getValorKm());
        dto.setTarifaMinima(tarifa.getTarifaMinima());
        dto.setActiva(tarifa.getActiva());
        return dto;
    }
}
