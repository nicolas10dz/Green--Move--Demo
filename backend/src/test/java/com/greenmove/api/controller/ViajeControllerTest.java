package com.greenmove.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import com.greenmove.api.dto.ViajeResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.SinPermisoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.service.JwtService;
import com.greenmove.api.service.ViajeService;

@WebMvcTest(ViajeController.class)
class ViajeControllerTest {

    private static final String SOLICITUD = """
            { "origen": "Unicentro", "destino": "Parque de la Vida", "distanciaKm": 4.5 }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private ViajeService viajeService;

    // ---------- T8: solicitar ----------

    @Test
    void pasajeroSolicitaViajeYRecibe201ConElPrecio() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.solicitar(eq(1), any())).thenReturn(viaje(10, 1, null, "solicitado"));

        mockMvc.perform(post("/api/viajes").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(SOLICITUD))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idViaje").value(10))
                .andExpect(jsonPath("$.idPasajero").value(1))
                .andExpect(jsonPath("$.idConductor").isEmpty())
                .andExpect(jsonPath("$.idVehiculo").isEmpty())
                .andExpect(jsonPath("$.idTarifa").value(1))
                .andExpect(jsonPath("$.origen").value("Unicentro"))
                .andExpect(jsonPath("$.destino").value("Parque de la Vida"))
                .andExpect(jsonPath("$.distanciaKm").value(4.5))
                .andExpect(jsonPath("$.precio").value(8400))
                .andExpect(jsonPath("$.estado").value("solicitado"))
                .andExpect(jsonPath("$.calificacion").isEmpty())
                .andExpect(jsonPath("$.comentario").isEmpty())
                .andExpect(jsonPath("$.fecha").value("2026-12-05T10:00:00"));
    }

    @Test
    void conductorYAdministradorNoSolicitanViajes() throws Exception {
        for (RolEnum rol : List.of(RolEnum.CONDUCTOR, RolEnum.ADMINISTRADOR)) {
            TokenDePrueba.comoUsuario(jwtService, 2, rol);
            mockMvc.perform(post("/api/viajes").header("Authorization", TokenDePrueba.HEADER)
                    .contentType(MediaType.APPLICATION_JSON).content(SOLICITUD))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(viajeService);
    }

    @Test
    void sinTarifaActivaDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.solicitar(eq(1), any())).thenThrow(new ConflictoException("No hay una tarifa activa"));

        mockMvc.perform(post("/api/viajes").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(SOLICITUD))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("No hay una tarifa activa"));
    }

    @Test
    void distanciaInvalidaDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.solicitar(eq(1), any()))
                .thenThrow(new ValidacionException("La distancia debe ser mayor que 0"));

        mockMvc.perform(post("/api/viajes").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"origen\": \"A\", \"destino\": \"B\", \"distanciaKm\": 0 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La distancia debe ser mayor que 0"));
    }

    // ---------- T9: listar, disponibles y detalle ----------

    @Test
    void pasajeroListaSusViajes() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.listar(1, "pasajero", null, null)).thenReturn(List.of(viaje(1, 1, 2, "finalizado")));

        mockMvc.perform(get("/api/viajes").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].idPasajero").value(1));
    }

    @Test
    void administradorFiltraPorEstadoYUsuario() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(viajeService.listar(3, "administrador", "finalizado", 2))
                .thenReturn(List.of(viaje(1, 1, 2, "finalizado")));

        mockMvc.perform(get("/api/viajes").param("estado", "finalizado").param("idUsuario", "2")
                .header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("finalizado"));
    }

    @Test
    void pasajeroQueFiltraPorUsuarioRecibe403() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.listar(1, "pasajero", null, 4))
                .thenThrow(new SinPermisoException("Solo el administrador puede filtrar por usuario"));

        mockMvc.perform(get("/api/viajes").param("idUsuario", "4").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Solo el administrador puede filtrar por usuario"));
    }

    @Test
    void idUsuarioQueNoEsNumeroDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);

        mockMvc.perform(get("/api/viajes").param("idUsuario", "abc").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(viajeService);
    }

    @Test
    void conductorVeLosDisponibles() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.disponibles()).thenReturn(List.of(viaje(5, 1, null, "solicitado")));

        mockMvc.perform(get("/api/viajes/disponibles").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idViaje").value(5))
                .andExpect(jsonPath("$[0].estado").value("solicitado"));
    }

    @Test
    void pasajeroYAdministradorNoVenDisponibles() throws Exception {
        for (RolEnum rol : List.of(RolEnum.PASAJERO, RolEnum.ADMINISTRADOR)) {
            TokenDePrueba.comoUsuario(jwtService, 1, rol);
            mockMvc.perform(get("/api/viajes/disponibles").header("Authorization", TokenDePrueba.HEADER))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(viajeService);
    }

    @Test
    void detalleDelViaje() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.detalle(1, 1, "pasajero")).thenReturn(viaje(1, 1, 2, "finalizado"));

        mockMvc.perform(get("/api/viajes/1").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idViaje").value(1))
                .andExpect(jsonPath("$.idConductor").value(2));
    }

    @Test
    void detalleDeViajeAjenoDevuelve403() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 4, RolEnum.PASAJERO);
        when(viajeService.detalle(1, 4, "pasajero"))
                .thenThrow(new SinPermisoException("No tienes permiso para ver este viaje"));

        mockMvc.perform(get("/api/viajes/1").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden());
    }

    @Test
    void detalleDeViajeQueNoExisteDevuelve404() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(viajeService.detalle(99, 3, "administrador")).thenThrow(new NoEncontradoException("Viaje no encontrado"));

        mockMvc.perform(get("/api/viajes/99").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Viaje no encontrado"));
    }

    // ---------- T10: aceptar ----------

    @Test
    void conductorAceptaViaje() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.aceptar(eq(5), eq(2), any())).thenReturn(viaje(5, 1, 2, "aceptado"));

        mockMvc.perform(patch("/api/viajes/5/aceptar").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"idVehiculo\": 1 }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("aceptado"))
                .andExpect(jsonPath("$.idConductor").value(2))
                .andExpect(jsonPath("$.idVehiculo").value(1));
    }

    @Test
    void pasajeroYAdministradorNoAceptanViajes() throws Exception {
        for (RolEnum rol : List.of(RolEnum.PASAJERO, RolEnum.ADMINISTRADOR)) {
            TokenDePrueba.comoUsuario(jwtService, 1, rol);
            mockMvc.perform(patch("/api/viajes/5/aceptar").header("Authorization", TokenDePrueba.HEADER)
                    .contentType(MediaType.APPLICATION_JSON).content("{ \"idVehiculo\": 1 }"))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(viajeService);
    }

    @Test
    void aceptarConVehiculoAjenoDevuelve403() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 7, RolEnum.CONDUCTOR);
        when(viajeService.aceptar(eq(5), eq(7), any()))
                .thenThrow(new SinPermisoException("El vehículo no pertenece a este conductor"));

        mockMvc.perform(patch("/api/viajes/5/aceptar").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"idVehiculo\": 1 }"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("El vehículo no pertenece a este conductor"));
    }

    @Test
    void aceptarViajeQueNoEstaSolicitadoDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.aceptar(eq(5), eq(2), any())).thenThrow(new ConflictoException(
                "Solo se puede aceptar un viaje en estado solicitado (estado actual: aceptado)"));

        mockMvc.perform(patch("/api/viajes/5/aceptar").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"idVehiculo\": 1 }"))
                .andExpect(status().isConflict());
    }

    // ---------- Spec 005 T3 y T4: notificacion en la respuesta de aceptar y finalizar ----------

    @Test
    void aceptarIncluyeLaNotificacionEnLaRespuesta() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        ViajeResponseDTO aceptado = viaje(5, 1, 2, "aceptado");
        aceptado.setNotificacion(new NotificacionDTO(false, "El servicio de correos no está configurado"));
        when(viajeService.aceptar(eq(5), eq(2), any())).thenReturn(aceptado);

        mockMvc.perform(patch("/api/viajes/5/aceptar").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"idVehiculo\": 1 }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("aceptado"))
                .andExpect(jsonPath("$.notificacion.enviado").value(false))
                .andExpect(jsonPath("$.notificacion.mensaje").value("El servicio de correos no está configurado"));
    }

    @Test
    void finalizarIncluyeLaNotificacionEnLaRespuesta() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        ViajeResponseDTO finalizado = viaje(5, 1, 2, "finalizado");
        finalizado.setNotificacion(new NotificacionDTO(true, "Correo enviado a ana@correo.com"));
        when(viajeService.finalizar(5, 2)).thenReturn(finalizado);

        mockMvc.perform(patch("/api/viajes/5/finalizar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("finalizado"))
                .andExpect(jsonPath("$.notificacion.enviado").value(true))
                .andExpect(jsonPath("$.notificacion.mensaje").value("Correo enviado a ana@correo.com"));
    }

    @Test
    void lasAccionesSinCorreoNoTraenNotificacion() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.iniciar(5, 2)).thenReturn(viaje(5, 1, 2, "en_curso"));

        mockMvc.perform(patch("/api/viajes/5/iniciar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificacion").doesNotExist());
    }

    // ---------- T11: iniciar y finalizar ----------

    @Test
    void conductorIniciaYFinalizaViaje() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.iniciar(5, 2)).thenReturn(viaje(5, 1, 2, "en_curso"));
        when(viajeService.finalizar(5, 2)).thenReturn(viaje(5, 1, 2, "finalizado"));

        mockMvc.perform(patch("/api/viajes/5/iniciar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("en_curso"));
        mockMvc.perform(patch("/api/viajes/5/finalizar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("finalizado"));
    }

    @Test
    void saltarseUnPasoDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.finalizar(5, 2)).thenThrow(new ConflictoException(
                "Solo se puede finalizar un viaje en estado en_curso (estado actual: aceptado)"));

        mockMvc.perform(patch("/api/viajes/5/finalizar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Solo se puede finalizar un viaje en estado en_curso (estado actual: aceptado)"));
    }

    @Test
    void conductorAjenoRecibe403AlIniciar() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 7, RolEnum.CONDUCTOR);
        when(viajeService.iniciar(5, 7))
                .thenThrow(new SinPermisoException("Solo el conductor del viaje puede iniciarlo"));

        mockMvc.perform(patch("/api/viajes/5/iniciar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden());
    }

    @Test
    void pasajeroYAdministradorNoInicianNiFinalizan() throws Exception {
        for (RolEnum rol : List.of(RolEnum.PASAJERO, RolEnum.ADMINISTRADOR)) {
            TokenDePrueba.comoUsuario(jwtService, 1, rol);
            mockMvc.perform(patch("/api/viajes/5/iniciar").header("Authorization", TokenDePrueba.HEADER))
                    .andExpect(status().isForbidden());
            mockMvc.perform(patch("/api/viajes/5/finalizar").header("Authorization", TokenDePrueba.HEADER))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(viajeService);
    }

    // ---------- T12: cancelar ----------

    @Test
    void pasajeroYConductorCancelan() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.cancelar(5, 1, "pasajero")).thenReturn(viaje(5, 1, null, "cancelado"));
        mockMvc.perform(patch("/api/viajes/5/cancelar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("cancelado"));

        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(viajeService.cancelar(6, 2, "conductor")).thenReturn(viaje(6, 1, 2, "cancelado"));
        mockMvc.perform(patch("/api/viajes/6/cancelar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("cancelado"));
    }

    @Test
    void cancelarViajeFinalizadoDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.cancelar(5, 1, "pasajero"))
                .thenThrow(new ConflictoException("No se puede cancelar un viaje finalizado"));

        mockMvc.perform(patch("/api/viajes/5/cancelar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("No se puede cancelar un viaje finalizado"));
    }

    @Test
    void cancelarViajeAjenoDevuelve403() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 4, RolEnum.PASAJERO);
        when(viajeService.cancelar(5, 4, "pasajero")).thenThrow(
                new SinPermisoException("Solo el pasajero o el conductor del viaje pueden cancelarlo"));

        mockMvc.perform(patch("/api/viajes/5/cancelar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorNoCancela() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);

        mockMvc.perform(patch("/api/viajes/5/cancelar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden());
        verifyNoInteractions(viajeService);
    }

    // ---------- T13: calificar ----------

    @Test
    void pasajeroCalificaViaje() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        ViajeResponseDTO calificado = viaje(5, 1, 2, "finalizado");
        calificado.setCalificacion(5);
        calificado.setComentario("Excelente");
        when(viajeService.calificar(eq(5), eq(1), any())).thenReturn(calificado);

        mockMvc.perform(post("/api/viajes/5/calificacion").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"calificacion\": 5, \"comentario\": \"Excelente\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(5))
                .andExpect(jsonPath("$.comentario").value("Excelente"));
    }

    @Test
    void calificacionFueraDeRangoDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.calificar(eq(5), eq(1), any()))
                .thenThrow(new ValidacionException("La calificación debe ser un número de 1 a 5"));

        mockMvc.perform(post("/api/viajes/5/calificacion").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"calificacion\": 6 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La calificación debe ser un número de 1 a 5"));
    }

    @Test
    void calificarViajeNoFinalizadoORepetidoDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(viajeService.calificar(eq(5), eq(1), any()))
                .thenThrow(new ConflictoException("El viaje ya fue calificado"));

        mockMvc.perform(post("/api/viajes/5/calificacion").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"calificacion\": 5 }"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El viaje ya fue calificado"));
    }

    @Test
    void calificarViajeDeOtroPasajeroDevuelve403() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 4, RolEnum.PASAJERO);
        when(viajeService.calificar(eq(5), eq(4), any()))
                .thenThrow(new SinPermisoException("Solo el pasajero del viaje puede calificarlo"));

        mockMvc.perform(post("/api/viajes/5/calificacion").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"calificacion\": 5 }"))
                .andExpect(status().isForbidden());
    }

    @Test
    void conductorYAdministradorNoCalifican() throws Exception {
        for (RolEnum rol : List.of(RolEnum.CONDUCTOR, RolEnum.ADMINISTRADOR)) {
            TokenDePrueba.comoUsuario(jwtService, 2, rol);
            mockMvc.perform(post("/api/viajes/5/calificacion").header("Authorization", TokenDePrueba.HEADER)
                    .contentType(MediaType.APPLICATION_JSON).content("{ \"calificacion\": 5 }"))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(viajeService);
    }

    @Test
    void calificacionQueNoEsNumeroDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);

        mockMvc.perform(post("/api/viajes/5/calificacion").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{ \"calificacion\": \"cinco\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El cuerpo de la petición no es válido"));
        verifyNoInteractions(viajeService);
    }

    // ---------- utilidades ----------

    static ViajeResponseDTO viaje(Integer id, Integer idPasajero, Integer idConductor, String estado) {
        ViajeResponseDTO dto = new ViajeResponseDTO();
        dto.setIdViaje(id);
        dto.setIdPasajero(idPasajero);
        dto.setIdConductor(idConductor);
        dto.setIdVehiculo(idConductor == null ? null : 1);
        dto.setIdTarifa(1);
        dto.setOrigen("Unicentro");
        dto.setDestino("Parque de la Vida");
        dto.setDistanciaKm(new BigDecimal("4.5"));
        dto.setPrecio(new BigDecimal("8400"));
        dto.setEstado(estado);
        dto.setFecha(LocalDateTime.of(2026, 12, 5, 10, 0));
        return dto;
    }
}
