package com.greenmove.api.dto;

import com.greenmove.api.entity.Vehiculo;

import lombok.Data;

/**
 * Salida "vehiculo" del contrato de la API.
 */
@Data
public class VehiculoResponseDTO {
    private Integer idVehiculo;
    private Integer idConductor;
    private String placa;
    private String marca;
    private String modelo;
    private String color;

    public static VehiculoResponseDTO from(Vehiculo vehiculo) {
        VehiculoResponseDTO dto = new VehiculoResponseDTO();
        dto.setIdVehiculo(vehiculo.getIdVehiculo());
        dto.setIdConductor(vehiculo.getIdConductor());
        dto.setPlaca(vehiculo.getPlaca());
        dto.setMarca(vehiculo.getMarca());
        dto.setModelo(vehiculo.getModelo());
        dto.setColor(vehiculo.getColor());
        return dto;
    }
}
