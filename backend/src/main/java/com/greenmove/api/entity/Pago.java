package com.greenmove.api.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.greenmove.api.enums.EstadoPago;
import com.greenmove.api.enums.EstadoPagoConverter;
import com.greenmove.api.enums.MetodoPago;
import com.greenmove.api.enums.MetodoPagoConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Tabla pagos. Un viaje tiene como máximo un pago (id_viaje es UNIQUE).
 */
@Entity
@Data
@Table(name = "pagos")
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer idPago;

    @Column(name = "id_viaje")
    private Integer idViaje;

    // Se guarda en minúsculas (efectivo, tarjeta, nequi, daviplata)
    @Convert(converter = MetodoPagoConverter.class)
    @Column(name = "metodo")
    private MetodoPago metodo;

    @Column(name = "monto")
    private BigDecimal monto;

    // Se guarda en minúsculas (pendiente, pagado)
    @Convert(converter = EstadoPagoConverter.class)
    @Column(name = "estado")
    private EstadoPago estado;

    // La llena la base de datos (DEFAULT CURRENT_TIMESTAMP)
    @Column(name = "fecha_pago", insertable = false, updatable = false)
    private LocalDateTime fechaPago;
}
