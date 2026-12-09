package com.greenmove.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.greenmove.api.dto.VehiculoResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.service.JwtService;
import com.greenmove.api.service.VehiculoService;

@WebMvcTest(VehiculoController.class)
class VehiculoControllerTest {

    private static final String JSON = """
            { "placa": "ABC123", "marca": "Chevrolet", "modelo": "Spark", "color": "Blanco" }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private VehiculoService vehiculoService;

    @Test
    void conductorRegistraVehiculoYRecibe201() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(vehiculoService.crear(eq(2), any())).thenReturn(vehiculo());

        mockMvc.perform(post("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehiculo").value(1))
                .andExpect(jsonPath("$.idConductor").value(2))
                .andExpect(jsonPath("$.placa").value("ABC123"))
                .andExpect(jsonPath("$.marca").value("Chevrolet"))
                .andExpect(jsonPath("$.modelo").value("Spark"))
                .andExpect(jsonPath("$.color").value("Blanco"));
    }

    @Test
    void pasajeroNoPuedeRegistrarVehiculos() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);

        mockMvc.perform(post("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
        verifyNoInteractions(vehiculoService);
    }

    @Test
    void administradorNoPuedeRegistrarVehiculos() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);

        mockMvc.perform(post("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isForbidden());
        verify(vehiculoService, never()).crear(any(), any());
    }

    @Test
    void placaRepetidaDevuelve409() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(vehiculoService.crear(eq(2), any())).thenThrow(new ConflictoException("La placa ya está registrada"));

        mockMvc.perform(post("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("La placa ya está registrada"));
    }

    @Test
    void campoFaltanteDevuelve400() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(vehiculoService.crear(eq(2), any())).thenThrow(new ValidacionException("El campo placa es obligatorio"));

        mockMvc.perform(post("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El campo placa es obligatorio"));
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/vehiculos"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(vehiculoService);
    }

    @Test
    void conductorListaSusVehiculos() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 2, RolEnum.CONDUCTOR);
        when(vehiculoService.listar(2, "conductor")).thenReturn(List.of(vehiculo()));

        mockMvc.perform(get("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].placa").value("ABC123"));
    }

    @Test
    void administradorListaVehiculos() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        when(vehiculoService.listar(3, "administrador")).thenReturn(List.of(vehiculo()));

        mockMvc.perform(get("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void pasajeroNoPuedeListarVehiculos() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 1, RolEnum.PASAJERO);

        mockMvc.perform(get("/api/vehiculos").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isForbidden());
        verifyNoInteractions(vehiculoService);
    }

    private VehiculoResponseDTO vehiculo() {
        VehiculoResponseDTO dto = new VehiculoResponseDTO();
        dto.setIdVehiculo(1);
        dto.setIdConductor(2);
        dto.setPlaca("ABC123");
        dto.setMarca("Chevrolet");
        dto.setModelo("Spark");
        dto.setColor("Blanco");
        return dto;
    }
}
