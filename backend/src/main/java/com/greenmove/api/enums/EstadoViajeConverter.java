package com.greenmove.api.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convierte EstadoViaje al texto en minúsculas de la base de datos y viceversa.
 */
@Converter
public class EstadoViajeConverter implements AttributeConverter<EstadoViaje, String> {

    @Override
    public String convertToDatabaseColumn(EstadoViaje atributo) {
        return atributo == null ? null : atributo.getValor();
    }

    @Override
    public EstadoViaje convertToEntityAttribute(String columna) {
        return columna == null ? null : EstadoViaje.fromValor(columna);
    }
}
