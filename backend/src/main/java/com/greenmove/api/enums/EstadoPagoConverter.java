package com.greenmove.api.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convierte EstadoPago al texto en minúsculas de la base de datos y viceversa.
 */
@Converter
public class EstadoPagoConverter implements AttributeConverter<EstadoPago, String> {

    @Override
    public String convertToDatabaseColumn(EstadoPago atributo) {
        return atributo == null ? null : atributo.getValor();
    }

    @Override
    public EstadoPago convertToEntityAttribute(String columna) {
        return columna == null ? null : EstadoPago.fromValor(columna);
    }
}
