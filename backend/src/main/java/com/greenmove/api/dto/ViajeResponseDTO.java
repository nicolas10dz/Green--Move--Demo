package com.greenmove.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.greenmove.api.entity.Viaje;

import lombok.Data;

/**
 * Salida "viaje" del contrato de la API. El estado va en minúsculas (por ejemplo, en_curso).
 */
@Data
public class ViajeResponseDTO {
    private Integer idViaje;
    private Integer idPasajero;
    private Integer idConductor;
    private Integer idVehiculo;
    private Integer idTarifa;
    private String origen;
    private String destino;
    private BigDecimal distanciaKm;
    private BigDecimal precio;
    private String estado;
    private Integer calificacion;
    private String comentario;
    private LocalDateTime fecha;

    /**
     * Resultado del correo al pasajero (spec 005). Solo viene en las acciones que envían correo;
     * en las demás es null y no aparece en el JSON.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private NotificacionDTO notificacion;

    public static ViajeResponseDTO from(Viaje viaje) {
        ViajeResponseDTO dto = new ViajeResponseDTO();
        dto.setIdViaje(viaje.getIdViaje());
        dto.setIdPasajero(viaje.getIdPasajero());
        dto.setIdConductor(viaje.getIdConductor());
        dto.setIdVehiculo(viaje.getIdVehiculo());
        dto.setIdTarifa(viaje.getIdTarifa());
        dto.setOrigen(viaje.getOrigen());
        dto.setDestino(viaje.getDestino());
        dto.setDistanciaKm(viaje.getDistanciaKm());
        dto.setPrecio(viaje.getPrecio());
        dto.setEstado(viaje.getEstado() == null ? null : viaje.getEstado().getValor());
        dto.setCalificacion(viaje.getCalificacion());
        dto.setComentario(viaje.getComentario());
        dto.setFecha(viaje.getFecha());
        return dto;
    }
}
