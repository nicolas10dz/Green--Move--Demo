package com.greenmove.api.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Estados del pago (pagos.estado).
 * "valor" es el texto en minúsculas que se guarda en la base de datos.
 */
@RequiredArgsConstructor
@Getter
public enum EstadoPago {
    PENDIENTE("pendiente"),
    PAGADO("pagado");

    private final String valor;

    /**
     * Busca el valor a partir del texto guardado en la base de datos.
     *
     * @throws IllegalArgumentException si el texto no es válido
     */
    public static EstadoPago fromValor(String valor) {
        for (EstadoPago item : values()) {
            if (item.valor.equals(valor)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Valor no válido para EstadoPago: " + valor);
    }
}
