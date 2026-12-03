package com.greenmove.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.greenmove.api.service.JwtService;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // El filtro JWT se carga en @WebMvcTest y necesita este servicio
    @MockitoBean
    private JwtService jwtService;

    @Test
    void healthDevuelveStatusOk() throws Exception {
        // servletPath como en Tomcat: el filtro JWT lo usa para excluir /api/health
        mockMvc.perform(get("/api/health").servletPath("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }
}
