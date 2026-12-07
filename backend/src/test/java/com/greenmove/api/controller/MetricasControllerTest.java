package com.greenmove.api.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.greenmove.api.dto.MetricasResponseDTO;
import com.greenmove.api.dto.ViajesPorConductorDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.service.JwtService;
import com.greenmove.api.service.MetricasService;

@WebMvcTest(MetricasController.class)
class MetricasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private MetricasService metricasService;

    @Test
    void administradorRecibeElJsonDelPlan() throws Exception {
        TokenDePrueba.comoUsuario(jwtService, 3, RolEnum.ADMINISTRADOR);
        Map<String, Long> porEstado = new LinkedHashMap<>();
        porEstado.put("solicitado", 0L);
        porEstado.put("aceptado", 0L);
        porEstado.put("en_curso", 0L);
        porEstado.put("finalizado", 1L);
        porEstado.put("cancelado", 0L);
        MetricasResponseDTO metricas = new MetricasResponseDTO();
        metricas.setViajesPorEstado(porEstado);
        metricas.setIngresosTotales(new BigDecimal("8400"));
        metricas.setCalificacionPromedio(5.0);
        metricas.setViajesPorConductor(List.of(new ViajesPorConductorDTO(2, "Carlos Rojas", 1L)));
        when(metricasService.obtener()).thenReturn(metricas);

        // El JSON exacto del plan.md (strict: sin campos de más ni de menos)
        mockMvc.perform(get("/api/metricas").header("Authorization", TokenDePrueba.HEADER))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        { "viajesPorEstado": { "solicitado": 0, "aceptado": 0, "en_curso": 0, "finalizado": 1, "cancelado": 0 },
                          "ingresosTotales": 8400, "calificacionPromedio": 5.0,
                          "viajesPorConductor": [ { "idConductor": 2, "nombre": "Carlos Rojas", "viajes": 1 } ] }
                        """, true));
    }

    @Test
    void pasajeroYConductorNoVenMetricas() throws Exception {
        for (RolEnum rol : List.of(RolEnum.PASAJERO, RolEnum.CONDUCTOR)) {
            TokenDePrueba.comoUsuario(jwtService, 1, rol);
            mockMvc.perform(get("/api/metricas").header("Authorization", TokenDePrueba.HEADER))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(metricasService);
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/metricas")).andExpect(status().isUnauthorized());
        verifyNoInteractions(metricasService);
    }
}
