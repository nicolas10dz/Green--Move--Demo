package com.greenmove.api.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.enums.EstadoViajeConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Tabla viajes, la principal del sistema.
 * id_conductor e id_vehiculo quedan vacíos hasta que un conductor acepta el viaje.
 */
@Entity
@Data
@Table(name = "viajes")
public class Viaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_viaje")
    private Integer idViaje;

    @Column(name = "id_pasajero")
    private Integer idPasajero;

    @Column(name = "id_conductor")
    private Integer idConductor;

    @Column(name = "id_vehiculo")
    private Integer idVehiculo;

    @Column(name = "id_tarifa")
    private Integer idTarifa;

    @Column(name = "origen")
    private String origen;

    @Column(name = "destino")
    private String destino;

    @Column(name = "distancia_km")
    private BigDecimal distanciaKm;

    // Lo calcula el procedimiento calcular_precio_viaje
    @Column(name = "precio")
    private BigDecimal precio;

    // Se guarda en minúsculas (solicitado, aceptado, en_curso, finalizado, cancelado)
    @Convert(converter = EstadoViajeConverter.class)
    @Column(name = "estado")
    private EstadoViaje estado;

    // De 1 a 5, la pone el pasajero
    @Column(name = "calificacion")
    private Integer calificacion;

    @Column(name = "comentario")
    private String comentario;

    // La llena la base de datos (DEFAULT CURRENT_TIMESTAMP)
    @Column(name = "fecha", insertable = false, updatable = false)
    private LocalDateTime fecha;
}
