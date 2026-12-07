package com.greenmove.api.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Roles de Green Move. "valor" es el texto que se guarda en la columna
 * usuarios.rol de la base de datos y dentro del token JWT.
 */
@RequiredArgsConstructor
@Getter
public enum RolEnum {
    PASAJERO(1L, "pasajero"),
    CONDUCTOR(2L, "conductor"),
    ADMINISTRADOR(3L, "administrador");

    private final Long id;
    private final String valor;

    /**
     * Busca el rol a partir del texto guardado en la base de datos.
     *
     * @throws IllegalArgumentException si el texto no es un rol válido
     */
    public static RolEnum fromValor(String valor) {
        for (RolEnum rol : values()) {
            if (rol.valor.equals(valor)) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol no válido: " + valor);
    }
}
