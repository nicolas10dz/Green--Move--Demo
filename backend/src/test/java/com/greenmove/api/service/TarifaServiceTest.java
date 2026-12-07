package com.greenmove.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.greenmove.api.dto.TarifaRequestDTO;
import com.greenmove.api.dto.TarifaResponseDTO;
import com.greenmove.api.entity.Tarifa;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.TarifaRepository;

@ExtendWith(MockitoExtension.class)
class TarifaServiceTest {

    @Mock
    private TarifaRepository tarifaRepository;

    @InjectMocks
    private TarifaService tarifaService;

    @Test
    void listarDevuelveTodasLasTarifas() {
        when(tarifaRepository.findAll()).thenReturn(List.of(tarifa(1, true), tarifa(2, false)));

        assertEquals(2, tarifaService.listar().size());
    }

    @Test
    void obtenerActivaDevuelveLaTarifaActiva() {
        when(tarifaRepository.findFirstByActivaTrue()).thenReturn(Optional.of(tarifa(1, true)));

        TarifaResponseDTO activa = tarifaService.obtenerActiva();

        assertEquals(1, activa.getIdTarifa());
        assertTrue(activa.getActiva());
    }

    @Test
    void sinTarifaActivaLanzaNoEncontrado() {
        when(tarifaRepository.findFirstByActivaTrue()).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> tarifaService.obtenerActiva());
    }

    @Test
    void crearGuardaLaTarifaInactiva() {
        when(tarifaRepository.save(any(Tarifa.class))).thenAnswer(invocacion -> {
            Tarifa guardada = invocacion.getArgument(0);
            guardada.setIdTarifa(2);
            return guardada;
        });

        TarifaResponseDTO creada = tarifaService.crear(request("Nocturna", "4000", "1500", "8000"));

        assertEquals(2, creada.getIdTarifa());
        assertEquals("Nocturna", creada.getNombre());
        assertEquals(new BigDecimal("1500"), creada.getValorKm());
        assertFalse(creada.getActiva());
    }

    @Test
    void crearConDatoFaltanteONegativoSeRechaza() {
        assertThrows(ValidacionException.class, () -> tarifaService.crear(request(" ", "3000", "1200", "6000")));
        assertThrows(ValidacionException.class, () -> tarifaService.crear(request("X", null, "1200", "6000")));
        assertThrows(ValidacionException.class, () -> tarifaService.crear(request("X", "3000", "-1", "6000")));
        verify(tarifaRepository, never()).save(any());
    }

    @Test
    void editarCambiaLosValoresYConservaSiEstaActiva() {
        when(tarifaRepository.findById(1)).thenReturn(Optional.of(tarifa(1, true)));
        when(tarifaRepository.save(any(Tarifa.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        TarifaResponseDTO editada = tarifaService.editar(1, request("Estandar 2027", "3500", "1300", "6500"));

        assertEquals("Estandar 2027", editada.getNombre());
        assertEquals(new BigDecimal("3500"), editada.getTarifaBase());
        assertTrue(editada.getActiva());
    }

    @Test
    void editarTarifaQueNoExisteLanzaNoEncontrado() {
        when(tarifaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class,
                () -> tarifaService.editar(99, request("X", "1", "1", "1")));
    }

    @Test
    void activarDejaInactivasALasDemas() {
        Tarifa estandar = tarifa(1, true);
        Tarifa nocturna = tarifa(2, false);
        when(tarifaRepository.findById(2)).thenReturn(Optional.of(nocturna));
        when(tarifaRepository.findByActivaTrue()).thenReturn(List.of(estandar));
        when(tarifaRepository.save(any(Tarifa.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        TarifaResponseDTO activada = tarifaService.activar(2);

        assertEquals(2, activada.getIdTarifa());
        assertTrue(activada.getActiva());
        assertTrue(nocturna.getActiva());
        assertFalse(estandar.getActiva());
        verify(tarifaRepository).saveAll(List.of(estandar));
    }

    @Test
    void activarLaTarifaQueYaEstaActivaLaDejaActiva() {
        Tarifa estandar = tarifa(1, true);
        when(tarifaRepository.findById(1)).thenReturn(Optional.of(estandar));
        when(tarifaRepository.findByActivaTrue()).thenReturn(List.of(estandar));
        when(tarifaRepository.save(any(Tarifa.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertTrue(tarifaService.activar(1).getActiva());
        assertTrue(estandar.getActiva());
    }

    @Test
    void activarCorrigeSiHabiaVariasActivas() {
        Tarifa a = tarifa(1, true);
        Tarifa b = tarifa(2, true);
        Tarifa c = tarifa(3, false);
        when(tarifaRepository.findById(3)).thenReturn(Optional.of(c));
        when(tarifaRepository.findByActivaTrue()).thenReturn(List.of(a, b));
        when(tarifaRepository.save(any(Tarifa.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        tarifaService.activar(3);

        assertFalse(a.getActiva());
        assertFalse(b.getActiva());
        assertTrue(c.getActiva());
    }

    @Test
    void activarTarifaQueNoExisteLanzaNoEncontrado() {
        when(tarifaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> tarifaService.activar(99));
        verify(tarifaRepository, never()).save(any());
    }

    private TarifaRequestDTO request(String nombre, String base, String km, String minima) {
        TarifaRequestDTO request = new TarifaRequestDTO();
        request.setNombre(nombre);
        request.setTarifaBase(base == null ? null : new BigDecimal(base));
        request.setValorKm(km == null ? null : new BigDecimal(km));
        request.setTarifaMinima(minima == null ? null : new BigDecimal(minima));
        return request;
    }

    static Tarifa tarifa(Integer id, boolean activa) {
        Tarifa tarifa = new Tarifa();
        tarifa.setIdTarifa(id);
        tarifa.setNombre("Tarifa " + id);
        tarifa.setTarifaBase(new BigDecimal("3000"));
        tarifa.setValorKm(new BigDecimal("1200"));
        tarifa.setTarifaMinima(new BigDecimal("6000"));
        tarifa.setActiva(activa);
        return tarifa;
    }
}
