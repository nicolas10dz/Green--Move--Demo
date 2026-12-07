package com.greenmove.api.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EnumConverterTest {

    private final EstadoViajeConverter estadoViajeConverter = new EstadoViajeConverter();
    private final MetodoPagoConverter metodoPagoConverter = new MetodoPagoConverter();
    private final EstadoPagoConverter estadoPagoConverter = new EstadoPagoConverter();

    @Test
    void estadoViajeSeGuardaEnMinusculas() {
        assertEquals("solicitado", estadoViajeConverter.convertToDatabaseColumn(EstadoViaje.SOLICITADO));
        assertEquals("aceptado", estadoViajeConverter.convertToDatabaseColumn(EstadoViaje.ACEPTADO));
        assertEquals("en_curso", estadoViajeConverter.convertToDatabaseColumn(EstadoViaje.EN_CURSO));
        assertEquals("finalizado", estadoViajeConverter.convertToDatabaseColumn(EstadoViaje.FINALIZADO));
        assertEquals("cancelado", estadoViajeConverter.convertToDatabaseColumn(EstadoViaje.CANCELADO));
    }

    @Test
    void estadoViajeSeLeeDesdeLaBase() {
        for (EstadoViaje estado : EstadoViaje.values()) {
            assertEquals(estado, estadoViajeConverter.convertToEntityAttribute(estado.getValor()));
        }
    }

    @Test
    void metodoPagoSeGuardaYSeLeeEnMinusculas() {
        assertEquals("efectivo", metodoPagoConverter.convertToDatabaseColumn(MetodoPago.EFECTIVO));
        assertEquals("tarjeta", metodoPagoConverter.convertToDatabaseColumn(MetodoPago.TARJETA));
        assertEquals("nequi", metodoPagoConverter.convertToDatabaseColumn(MetodoPago.NEQUI));
        assertEquals("daviplata", metodoPagoConverter.convertToDatabaseColumn(MetodoPago.DAVIPLATA));
        for (MetodoPago metodo : MetodoPago.values()) {
            assertEquals(metodo, metodoPagoConverter.convertToEntityAttribute(metodo.getValor()));
        }
    }

    @Test
    void estadoPagoSeGuardaYSeLeeEnMinusculas() {
        assertEquals("pendiente", estadoPagoConverter.convertToDatabaseColumn(EstadoPago.PENDIENTE));
        assertEquals("pagado", estadoPagoConverter.convertToDatabaseColumn(EstadoPago.PAGADO));
        for (EstadoPago estado : EstadoPago.values()) {
            assertEquals(estado, estadoPagoConverter.convertToEntityAttribute(estado.getValor()));
        }
    }

    @Test
    void nullSeConservaEnAmbosSentidos() {
        assertNull(estadoViajeConverter.convertToDatabaseColumn(null));
        assertNull(estadoViajeConverter.convertToEntityAttribute(null));
        assertNull(metodoPagoConverter.convertToDatabaseColumn(null));
        assertNull(metodoPagoConverter.convertToEntityAttribute(null));
        assertNull(estadoPagoConverter.convertToDatabaseColumn(null));
        assertNull(estadoPagoConverter.convertToEntityAttribute(null));
    }

    @Test
    void valorNoValidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> estadoViajeConverter.convertToEntityAttribute("EN_CURSO"));
        assertThrows(IllegalArgumentException.class, () -> metodoPagoConverter.convertToEntityAttribute("bitcoin"));
        assertThrows(IllegalArgumentException.class, () -> estadoPagoConverter.convertToEntityAttribute("reembolsado"));
    }
}
