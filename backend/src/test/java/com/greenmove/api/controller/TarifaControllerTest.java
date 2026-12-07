package com.greenmove.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.greenmove.api.dto.TarifaResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.service.JwtService;
import com.greenmove.api.service.TarifaService;

@WebMvcTest(TarifaController.class)
class TarifaControllerTest {

    private static final String JSON = """
            { "nombre": "Estandar", "tarifaBase": 3000, "valorKm": 1200, "tarifaMinima": 6000 }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private TarifaService tarifaService;

    @Test
    void cualquierUsuarioAutenticadoListaLasTarifas() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(tarifaService.listar()).thenReturn(List.of(tarifa(true)));

        mockMvc.perform(get("/api/tarifas").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idTarifa").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Estandar"))
                .andExpect(jsonPath("$[0].tarifaBase").value(3000))
                .andExpect(jsonPath("$[0].valorKm").value(1200))
                .andExpect(jsonPath("$[0].tarifaMinima").value(6000))
                .andExpect(jsonPath("$[0].activa").value(true));
    }

    @Test
    void conductorVeLaTarifaActiva() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(tarifaService.obtenerActiva()).thenReturn(tarifa(true));

        mockMvc.perform(get("/api/tarifas/activa").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    void sinTarifaActivaDevuelve404() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);
        when(tarifaService.obtenerActiva()).thenThrow(new NoEncontradoException("No hay una tarifa activa"));

        mockMvc.perform(get("/api/tarifas/activa").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No hay una tarifa activa"));
    }

    @Test
    void sinTokenNoSeListan() throws Exception {
        mockMvc.perform(get("/api/tarifas")).andExpect(status().isUnauthorized());
        verifyNoInteractions(tarifaService);
    }

    @Test
    void administradorCreaTarifaYRecibe201() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(tarifaService.crear(any())).thenReturn(tarifa(false));

        mockMvc.perform(post("/api/tarifas").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTarifa").value(1))
                .andExpect(jsonPath("$.activa").value(false));
    }

    @Test
    void pasajeroYConductorNoCreanTarifas() throws Exception {
        for (RolEnum rol : List.of(RolEnum.PASAJERO, RolEnum.CONDUCTOR)) {
            TokenDePrueba.comoUsuario(jwtService, 1, rol);
            mockMvc.perform(post("/api/tarifas").header("Authorization", TokenDePrueba.HEADER)
                    .contentType(MediaType.APPLICATION_JSON).content(JSON))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(tarifaService);
    }

    @Test
    void datoInvalidoAlCrearDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(tarifaService.crear(any())).thenThrow(new ValidacionException("El campo valorKm no puede ser negativo"));

        mockMvc.perform(post("/api/tarifas").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El campo valorKm no puede ser negativo"));
    }

    @Test
    void administradorEditaTarifa() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(tarifaService.editar(eq(1), any())).thenReturn(tarifa(true));

        mockMvc.perform(put("/api/tarifas/1").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTarifa").value(1));
    }

    @Test
    void editarTarifaQueNoExisteDevuelve404() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(tarifaService.editar(eq(99), any())).thenThrow(new NoEncontradoException("Tarifa no encontrada"));

        mockMvc.perform(put("/api/tarifas/99").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void conductorNoEditaTarifas() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);

        mockMvc.perform(put("/api/tarifas/1").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isForbidden());
        verifyNoInteractions(tarifaService);
    }

    @Test
    void administradorActivaTarifa() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(tarifaService.activar(1)).thenReturn(tarifa(true));

        mockMvc.perform(patch("/api/tarifas/1/activar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTarifa").value(1))
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    void activarTarifaQueNoExisteDevuelve404() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(tarifaService.activar(99)).thenThrow(new NoEncontradoException("Tarifa no encontrada"));

        mockMvc.perform(patch("/api/tarifas/99/activar").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Tarifa no encontrada"));
    }

    @Test
    void pasajeroYConductorNoActivanTarifas() throws Exception {
        for (RolEnum rol : List.of(RolEnum.PASAJERO, RolEnum.CONDUCTOR)) {
            TokenDePrueba.comoUsuario(jwtService, 1, rol);
            mockMvc.perform(patch("/api/tarifas/1/activar").header("Authorization", TokenDePrueba.HEADER))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(tarifaService);
    }

    static TarifaResponseDTO tarifa(boolean activa) {
        TarifaResponseDTO dto = new TarifaResponseDTO();
        dto.setIdTarifa(1);
        dto.setNombre("Estandar");
        dto.setTarifaBase(new BigDecimal("3000"));
        dto.setValorKm(new BigDecimal("1200"));
        dto.setTarifaMinima(new BigDecimal("6000"));
        dto.setActiva(activa);
        return dto;
    }
}
