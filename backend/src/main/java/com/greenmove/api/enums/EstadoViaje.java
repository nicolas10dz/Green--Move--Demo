package com.greenmove.api.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Estados del viaje (viajes.estado). Solo se avanza en este orden; cancelado se permite mientras no esté finalizado.
 * "valor" es el texto en minúsculas que se guarda en la base de datos.
 */
@RequiredArgsConstructor
@Getter
public enum EstadoViaje {
    SOLICITADO("solicitado"),
    ACEPTADO("aceptado"),
    EN_CURSO("en_curso"),
    FINALIZADO("finalizado"),
    CANCELADO("cancelado");

    private final String valor;

    /**
     * Busca el valor a partir del texto guardado en la base de datos.
     *
     * @throws IllegalArgumentException si el texto no es válido
     */
    public static EstadoViaje fromValor(String valor) {
        for (EstadoViaje item : values()) {
            if (item.valor.equals(valor)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Valor no válido para EstadoViaje: " + valor);
    }
}
