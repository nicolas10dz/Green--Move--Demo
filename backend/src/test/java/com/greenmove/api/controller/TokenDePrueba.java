package com.greenmove.api.controller;

import static org.mockito.Mockito.when;

import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.service.JwtService;

/**
 * Configura el JwtService simulado para que el filtro JWT acepte "Bearer token-prueba"
 * como un usuario con el id y el rol indicados (para pruebas con @WebMvcTest).
 */
final class TokenDePrueba {

    static final String HEADER = "Bearer token-prueba";

    private TokenDePrueba() {
    }

    static void comoUsuario(JwtService jwtService, long userId, RolEnum rol) {
        when(jwtService.isTokenValid("token-prueba")).thenReturn(true);
        when(jwtService.extractUsername("token-prueba")).thenReturn("usuario@correo.com");
        when(jwtService.extractUserId("token-prueba")).thenReturn(userId);
        when(jwtService.extractRol("token-prueba")).thenReturn(rol.getValor());
    }
}
