package com.greenmove.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.greenmove.api.entity.Pago;

import lombok.Data;

/**
 * Salida "pago" del contrato de la API. Método y estado van en minúsculas.
 */
@Data
public class PagoResponseDTO {
    private Integer idPago;
    private Integer idViaje;
    private String metodo;
    private BigDecimal monto;
    private String estado;
    private LocalDateTime fechaPago;

    /**
     * Resultado del correo al pasajero (spec 005). Solo viene al registrar el pago;
     * al consultarlo es null y no aparece en el JSON.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private NotificacionDTO notificacion;

    public static PagoResponseDTO from(Pago pago) {
        PagoResponseDTO dto = new PagoResponseDTO();
        dto.setIdPago(pago.getIdPago());
        dto.setIdViaje(pago.getIdViaje());
        dto.setMetodo(pago.getMetodo() == null ? null : pago.getMetodo().getValor());
        dto.setMonto(pago.getMonto());
        dto.setEstado(pago.getEstado() == null ? null : pago.getEstado().getValor());
        dto.setFechaPago(pago.getFechaPago());
        return dto;
    }
}
