package com.greenmove.api.service;

import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    @Value("${security.jwt.token-expiration}")
    private long tokenExpiration;

    /**
     * Genera la firma secreta a partir de la secretKey del application.yaml
     *
     * @return Firma secreta para generar y validar el jwt
     */
    private SecretKey getSigninKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generar un jwt
     *
     * @param userId  id del usuario
     * @param nombre  nombre del usuario
     * @param correo  correo del usuario (es el "subject" del token)
     * @param rol     rol del usuario (pasajero, conductor o administrador)
     * @return String jwt
     */
    public String generateToken(Long userId, String nombre, String correo, String rol) {
        return Jwts.builder() // se empieza a construir el jwt
                .claims(Map.of("userId", userId)) // claims: datos del payload con la información del usuario
                .claims(Map.of("name", nombre))
                .claims(Map.of("rol", rol)).subject(correo) // a quién pertenece el token
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + tokenExpiration)) // expiración en ms
                .signWith(getSigninKey()) // firma con la llave secreta
                .compact(); // construye el string final
    }

    /**
     * Valida si el token es válido y si ha expirado o no
     *
     * @param token
     * @return Boolean
     */
    public Boolean isTokenValid(String token) {
        try {
            // El parser intenta descifrar la firma con nuestra llave secreta
            Jwts.parser().verifyWith(getSigninKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException e) {
            log.error("Token is invalid " + e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Ocurrió un error inesperado " + e.getMessage());
            return false;
        }
    }

    /**
     * Extrae un dato (claim) del payload del token
     */
    public <T> T extractClaims(String token, Function<Claims, T> resolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(getSigninKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return resolver.apply(claims);
    }

    /**
     * Extrae el propietario del token (el correo)
     */
    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    /**
     * Extrae el id del usuario
     */
    public long extractUserId(String token) {
        return extractClaims(token, claims -> claims.get("userId", Long.class));
    }

    /**
     * Extrae el rol del usuario (pasajero, conductor o administrador)
     */
    public String extractRol(String token) {
        return extractClaims(token, claims -> claims.get("rol", String.class));
    }

    public String refreshToken(String token) throws Exception {
        Claims claims;

        try {
            claims = Jwts.parser()
                    .verifyWith(getSigninKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new Exception("Token is expired " + e.getMessage());
        } catch (JwtException e) {
            throw new Exception("Token is invalid " + e.getMessage());
        } catch (Exception e) {
            throw new Exception("Server error " + e.getMessage());
        }

        return generateToken(
                claims.get("userId", Long.class),
                claims.get("name", String.class),
                claims.getSubject(),
                claims.get("rol", String.class));
    }

}
