package com.greenmove.api.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Tabla tarifas. Valores con los que el procedimiento calcular_precio_viaje calcula el precio.
 */
@Entity
@Data
@Table(name = "tarifas")
public class Tarifa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarifa")
    private Integer idTarifa;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "tarifa_base")
    private BigDecimal tarifaBase;

    @Column(name = "valor_km")
    private BigDecimal valorKm;

    @Column(name = "tarifa_minima")
    private BigDecimal tarifaMinima;

    @Column(name = "activa")
    private Boolean activa;
}
