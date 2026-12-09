package com.greenmove.api.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Métodos de pago permitidos (pagos.metodo).
 * "valor" es el texto en minúsculas que se guarda en la base de datos.
 */
@RequiredArgsConstructor
@Getter
public enum MetodoPago {
    EFECTIVO("efectivo"),
    TARJETA("tarjeta"),
    NEQUI("nequi"),
    DAVIPLATA("daviplata");

    private final String valor;

    /**
     * Busca el valor a partir del texto guardado en la base de datos.
     *
     * @throws IllegalArgumentException si el texto no es válido
     */
    public static MetodoPago fromValor(String valor) {
        for (MetodoPago item : values()) {
            if (item.valor.equals(valor)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Valor no válido para MetodoPago: " + valor);
    }
}
