package com.greenmove.api.service;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.greenmove.api.dto.NotificacionDTO;

import lombok.extern.slf4j.Slf4j;

/**
 * Pide al Worker de correos (spec 003) que envíe un correo.
 * Nunca lanza errores: si el Worker no está configurado, falla o tarda más de 5 segundos,
 * registra el error y devuelve enviado: false, para que la acción del viaje o del pago siga.
 */
@Slf4j
@Service
public class NotificationService {

    static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(5);

    private final String url;
    private final String apiKey;
    private final RestClient restClient;

    @Autowired
    public NotificationService(@Value("${worker.url:}") String url, @Value("${worker.api-key:}") String apiKey) {
        this(url, apiKey, TIEMPO_MAXIMO);
    }

    /** Permite a las pruebas usar un tiempo máximo más corto. */
    NotificationService(String url, String apiKey, Duration tiempoMaximo) {
        this.url = url == null ? "" : url.trim();
        this.apiKey = apiKey == null ? "" : apiKey;
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(tiempoMaximo);
        fabrica.setReadTimeout(tiempoMaximo);
        this.restClient = RestClient.builder().requestFactory(fabrica).build();
    }

    /**
     * Envía un correo por el Worker: POST a worker.url con el header X-API-Key
     * y el cuerpo { destinatario, asunto, mensaje }.
     *
     * @return enviado: true si el Worker respondió 2xx; enviado: false en cualquier otro caso
     */
    public NotificacionDTO enviar(String destinatario, String asunto, String mensaje) {
        if (url.isEmpty()) {
            log.warn("WORKER_URL no está configurada: no se envía el correo '{}'", asunto);
            return new NotificacionDTO(false, "El servicio de correos no está configurado");
        }
        if (destinatario == null || destinatario.isBlank()) {
            log.warn("No hay correo del destinatario: no se envía el correo '{}'", asunto);
            return new NotificacionDTO(false, "No se encontró el correo del destinatario");
        }
        try {
            Map<?, ?> respuesta = restClient.post()
                    .uri(url)
                    .header("X-API-Key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("destinatario", destinatario, "asunto", asunto, "mensaje", mensaje))
                    .retrieve()
                    .body(Map.class);
            Object texto = respuesta == null ? null : respuesta.get("mensaje");
            return new NotificacionDTO(true, texto != null ? texto.toString() : "Correo enviado a " + destinatario);
        } catch (RestClientResponseException e) {
            log.error("El Worker respondió {} al enviar el correo '{}': {}", e.getStatusCode().value(), asunto,
                    e.getResponseBodyAsString());
            return new NotificacionDTO(false,
                    "No se pudo enviar el correo (el Worker respondió " + e.getStatusCode().value() + ")");
        } catch (Exception e) {
            log.error("No se pudo contactar al Worker para enviar el correo '{}': {}", asunto, e.getMessage());
            return new NotificacionDTO(false, "No se pudo enviar el correo: el servicio de correos no respondió");
        }
    }
}
