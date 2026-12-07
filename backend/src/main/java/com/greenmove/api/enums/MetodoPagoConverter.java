package com.greenmove.api.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convierte MetodoPago al texto en minúsculas de la base de datos y viceversa.
 */
@Converter
public class MetodoPagoConverter implements AttributeConverter<MetodoPago, String> {

    @Override
    public String convertToDatabaseColumn(MetodoPago atributo) {
        return atributo == null ? null : atributo.getValor();
    }

    @Override
    public MetodoPago convertToEntityAttribute(String columna) {
        return columna == null ? null : MetodoPago.fromValor(columna);
    }
}
