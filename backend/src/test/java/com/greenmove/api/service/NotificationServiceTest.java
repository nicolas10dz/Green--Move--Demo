package com.greenmove.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.greenmove.api.dto.NotificacionDTO;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Prueba NotificationService contra un Worker simulado: un servidor HTTP local del JDK
 * (com.sun.net.httpserver), sin dependencias nuevas ni internet.
 */
class NotificationServiceTest {

    private HttpServer servidor;
    private String url;

    // Lo que recibió el Worker simulado en la última petición
    private final AtomicReference<String> metodo = new AtomicReference<>();
    private final AtomicReference<String> clave = new AtomicReference<>();
    private final AtomicReference<String> tipo = new AtomicReference<>();
    private final AtomicReference<String> cuerpo = new AtomicReference<>();

    // Lo que responde el Worker simulado
    private volatile int codigo = 200;
    private volatile String respuesta = "{\"enviado\":true,\"mensaje\":\"Correo enviado a ana@correo.com\"}";
    private volatile long demoraMs = 0;

    @BeforeEach
    void iniciarWorkerSimulado() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/", this::atender);
        servidor.start();
        url = "http://127.0.0.1:" + servidor.getAddress().getPort() + "/";
    }

    @AfterEach
    void detenerWorkerSimulado() {
        servidor.stop(0);
    }

    private void atender(HttpExchange intercambio) throws IOException {
        metodo.set(intercambio.getRequestMethod());
        clave.set(intercambio.getRequestHeaders().getFirst("X-API-Key"));
        tipo.set(intercambio.getRequestHeaders().getFirst("Content-Type"));
        cuerpo.set(new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        if (demoraMs > 0) {
            try {
                Thread.sleep(demoraMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        byte[] bytes = respuesta.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().add("Content-Type", "application/json");
        try {
            intercambio.sendResponseHeaders(codigo, bytes.length);
            intercambio.getResponseBody().write(bytes);
        } catch (IOException e) {
            // El cliente ya cortó la conexión (prueba de tiempo agotado)
        } finally {
            intercambio.close();
        }
    }

    @Test
    void elTiempoMaximoEsDe5Segundos() {
        assertEquals(Duration.ofSeconds(5), NotificationService.TIEMPO_MAXIMO);
    }

    @Test
    void respuestaCorrectaDelWorkerDevuelveEnviadoTrue() {
        NotificationService servicio = new NotificationService(url, "clave-de-prueba");

        NotificacionDTO resultado = servicio.enviar("ana@correo.com", "Tu viaje fue aceptado", "Hola");

        assertTrue(resultado.isEnviado());
        assertEquals("Correo enviado a ana@correo.com", resultado.getMensaje());
        assertEquals("POST", metodo.get());
        assertEquals("clave-de-prueba", clave.get());
        assertTrue(tipo.get().startsWith("application/json"));
        assertTrue(cuerpo.get().contains("\"destinatario\":\"ana@correo.com\""));
        assertTrue(cuerpo.get().contains("\"asunto\":\"Tu viaje fue aceptado\""));
        assertTrue(cuerpo.get().contains("\"mensaje\":\"Hola\""));
    }

    @Test
    void siElWorkerNoDevuelveMensajeSeUsaUnoPorDefecto() {
        respuesta = "{\"enviado\":true}";
        NotificacionDTO resultado = new NotificationService(url, "k").enviar("ana@correo.com", "Asunto", "Hola");

        assertTrue(resultado.isEnviado());
        assertEquals("Correo enviado a ana@correo.com", resultado.getMensaje());
    }

    @Test
    void errorDelWorkerDevuelveEnviadoFalseSinLanzar() {
        for (int error : new int[] { 400, 401, 502, 500 }) {
            codigo = error;
            respuesta = "{\"enviado\":false,\"error\":\"falló\"}";

            NotificacionDTO resultado = new NotificationService(url, "k").enviar("ana@correo.com", "Asunto", "Hola");

            assertFalse(resultado.isEnviado());
            assertEquals("No se pudo enviar el correo (el Worker respondió " + error + ")", resultado.getMensaje());
        }
    }

    @Test
    void tiempoAgotadoDevuelveEnviadoFalseSinLanzar() {
        demoraMs = 2000;
        NotificationService servicio = new NotificationService(url, "k", Duration.ofMillis(300));

        long inicio = System.nanoTime();
        NotificacionDTO resultado = servicio.enviar("ana@correo.com", "Asunto", "Hola");
        long esperaMs = (System.nanoTime() - inicio) / 1_000_000;

        assertFalse(resultado.isEnviado());
        assertEquals("No se pudo enviar el correo: el servicio de correos no respondió", resultado.getMensaje());
        assertTrue(esperaMs < 1500, "Esperó " + esperaMs + " ms; debía cortar en ~300 ms");
    }

    @Test
    void workerApagadoDevuelveEnviadoFalseSinLanzar() {
        servidor.stop(0);

        NotificacionDTO resultado = new NotificationService(url, "k").enviar("ana@correo.com", "Asunto", "Hola");

        assertFalse(resultado.isEnviado());
        assertEquals("No se pudo enviar el correo: el servicio de correos no respondió", resultado.getMensaje());
    }

    @Test
    void urlVaciaNoLlamaAlWorkerYDevuelveEnviadoFalse() {
        for (String vacia : new String[] { "", "   ", null }) {
            NotificacionDTO resultado = new NotificationService(vacia, "k").enviar("ana@correo.com", "Asunto", "Hola");

            assertFalse(resultado.isEnviado());
            assertEquals("El servicio de correos no está configurado", resultado.getMensaje());
        }
        assertEquals(null, metodo.get());
    }

    @Test
    void sinCorreoDelDestinatarioNoLlamaAlWorker() {
        NotificacionDTO resultado = new NotificationService(url, "k").enviar(null, "Asunto", "Hola");

        assertFalse(resultado.isEnviado());
        assertEquals("No se encontró el correo del destinatario", resultado.getMensaje());
        assertEquals(null, metodo.get());
    }
}
