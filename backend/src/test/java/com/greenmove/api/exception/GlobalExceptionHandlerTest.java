package com.greenmove.api.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Prueba el formato { "error": "mensaje" } y el código HTTP de cada excepción,
 * con un controlador de prueba que lanza cada una (sin filtro JWT ni base de datos).
 */
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @RestController
    static class PruebaController {
        @GetMapping("/validacion")
        void validacion() {
            throw new ValidacionException("La distancia debe ser mayor que 0");
        }

        @GetMapping("/sin-permiso")
        void sinPermiso() {
            throw new SinPermisoException("El viaje no es tuyo");
        }

        @GetMapping("/no-encontrado")
        void noEncontrado() {
            throw new NoEncontradoException("Viaje no encontrado");
        }

        @GetMapping("/conflicto")
        void conflicto() {
            throw new ConflictoException("No hay una tarifa activa");
        }

        @GetMapping("/duplicado")
        void duplicado() {
            throw new DataIntegrityViolationException("Duplicate entry 'ABC123' for key 'placa'");
        }

        @GetMapping("/viajes/{id}")
        void porId(@PathVariable Integer id) {
        }

        @GetMapping("/con-parametro")
        void conParametro(@RequestParam("idViaje") Integer idViaje) {
        }

        @PostMapping("/cuerpo")
        void cuerpo(@RequestBody PruebaBody body) {
        }
    }

    record PruebaBody(Integer numero) {
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PruebaController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void validacionDevuelve400() throws Exception {
        mockMvc.perform(get("/validacion"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La distancia debe ser mayor que 0"));
    }

    @Test
    void sinPermisoDevuelve403() throws Exception {
        mockMvc.perform(get("/sin-permiso"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("El viaje no es tuyo"));
    }

    @Test
    void noEncontradoDevuelve404() throws Exception {
        mockMvc.perform(get("/no-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Viaje no encontrado"));
    }

    @Test
    void conflictoDevuelve409() throws Exception {
        mockMvc.perform(get("/conflicto"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("No hay una tarifa activa"));
    }

    @Test
    void restriccionDeLaBaseDevuelve409SinElMensajeDeMySql() throws Exception {
        mockMvc.perform(get("/duplicado"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("El registro ya existe o viola una restricción de la base de datos"));
    }

    @Test
    void parametroConTipoIncorrectoDevuelve400() throws Exception {
        mockMvc.perform(get("/viajes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El parámetro id no es válido"));
    }

    @Test
    void parametroFaltanteDevuelve400() throws Exception {
        mockMvc.perform(get("/con-parametro"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El parámetro idViaje es obligatorio"));
    }

    @Test
    void cuerpoMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/cuerpo").contentType(MediaType.APPLICATION_JSON).content("{ no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El cuerpo de la petición no es válido"));
    }
}
