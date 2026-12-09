package com.greenmove.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.greenmove.api.dto.NotificacionDTO;
import com.greenmove.api.dto.PagoResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.SinPermisoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.service.JwtService;
import com.greenmove.api.service.PagoService;

@WebMvcTest(PagoController.class)
class PagoControllerTest {

    private static final String PAGO = "{ \"idViaje\": 1, \"metodo\": \"nequi\" }";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private PagoService pagoService;

    @Test
    void pasajeroPagaYRecibe201() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(pagoService.registrar(eq(1), any())).thenReturn(pago());

        mockMvc.perform(post("/api/pagos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(PAGO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPago").value(1))
                .andExpect(jsonPath("$.idViaje").value(1))
                .andExpect(jsonPath("$.metodo").value("nequi"))
                .andExpect(jsonPath("$.monto").value(8400))
                .andExpect(jsonPath("$.estado").value("pagado"))
                .andExpect(jsonPath("$.fechaPago").value("2026-12-02T10:30:00"));
    }

    @Test
    void conductorYAdministradorNoPagan() throws Exception {
        for (RolEnum rol : List.of(RolEnum.CONDUCTOR, RolEnum.ADMINISTRADOR)) {
            TokenDePrueba.comoUsuario(jwtService, 2, rol);
            mockMvc.perform(post("/api/pagos").header("Authorization", TokenDePrueba.HEADER)
                    .contentType(MediaType.APPLICATION_JSON).content(PAGO))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(pagoService);
    }

    @Test
    void metodoNoPermitidoDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(pagoService.registrar(eq(1), any())).thenThrow(
                new ValidacionException("Método de pago no válido. Usa: efectivo, tarjeta, nequi o daviplata"));

        mockMvc.perform(post("/api/pagos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"idViaje\": 1, \"metodo\": \"bitcoin\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Método de pago no válido. Usa: efectivo, tarjeta, nequi o daviplata"));
    }

    @Test
    void viajeNoFinalizadoODoblePagoDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(pagoService.registrar(eq(1), any())).thenThrow(new ConflictoException("El viaje ya tiene un pago"));

        mockMvc.perform(post("/api/pagos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(PAGO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El viaje ya tiene un pago"));
    }

    @Test
    void consultarPagoDelViaje() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(pagoService.consultar(1, 2, "conductor")).thenReturn(pago());

        mockMvc.perform(get("/api/pagos").param("idViaje", "1").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPago").value(1));
    }

    @Test
    void consultarPagoDeViajeAjenoDevuelve403() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 4, RolEnum.PASAJERO);
        when(pagoService.consultar(1, 4, "pasajero"))
                .thenThrow(new SinPermisoException("No tienes permiso para ver el pago de este viaje"));

        mockMvc.perform(get("/api/pagos").param("idViaje", "1").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden());
    }

    @Test
    void viajeSinPagoDevuelve404() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(pagoService.consultar(5, 3, "administrador"))
                .thenThrow(new NoEncontradoException("El viaje no tiene pago"));

        mockMvc.perform(get("/api/pagos").param("idViaje", "5").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("El viaje no tiene pago"));
    }

    @Test
    void consultarSinIdViajeDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);

        mockMvc.perform(get("/api/pagos").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El parámetro idViaje es obligatorio"));
        verifyNoInteractions(pagoService);
    }

    // ---------- Spec 005 T5: notificacion en la respuesta del pago ----------

    @Test
    void pagarIncluyeLaNotificacionEnLaRespuesta() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        PagoResponseDTO pagado = pago();
        pagado.setNotificacion(new NotificacionDTO(false, "El servicio de correos no está configurado"));
        when(pagoService.registrar(eq(1), any())).thenReturn(pagado);

        mockMvc.perform(post("/api/pagos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(PAGO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("pagado"))
                .andExpect(jsonPath("$.notificacion.enviado").value(false))
                .andExpect(jsonPath("$.notificacion.mensaje").value("El servicio de correos no está configurado"));
    }

    @Test
    void consultarElPagoNoTraeNotificacion() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(pagoService.consultar(1, 1, "pasajero")).thenReturn(pago());

        mockMvc.perform(get("/api/pagos").param("idViaje", "1").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificacion").doesNotExist());
    }

    private PagoResponseDTO pago() {
        PagoResponseDTO dto = new PagoResponseDTO();
        dto.setIdPago(1);
        dto.setIdViaje(1);
        dto.setMetodo("nequi");
        dto.setMonto(new BigDecimal("8400"));
        dto.setEstado("pagado");
        dto.setFechaPago(LocalDateTime.of(2026, 12, 2, 10, 30));
        return dto;
    }
}
