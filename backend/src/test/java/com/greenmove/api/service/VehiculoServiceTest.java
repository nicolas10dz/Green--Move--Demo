package com.greenmove.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.greenmove.api.dto.VehiculoRequestDTO;
import com.greenmove.api.dto.VehiculoResponseDTO;
import com.greenmove.api.entity.Vehiculo;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.VehiculoRepository;

@ExtendWith(MockitoExtension.class)
class VehiculoServiceTest {

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private VehiculoService vehiculoService;

    @Test
    void crearGuardaElVehiculoANombreDelConductor() {
        when(vehiculoRepository.existsByPlaca("ABC123")).thenReturn(false);
        when(vehiculoRepository.save(any(Vehiculo.class))).thenAnswer(invocacion -> {
            Vehiculo guardado = invocacion.getArgument(0);
            guardado.setIdVehiculo(1);
            return guardado;
        });

        VehiculoResponseDTO respuesta = vehiculoService.crear(2, request(" ABC123 ", "Chevrolet", "Spark", "Blanco"));

        assertEquals(1, respuesta.getIdVehiculo());
        assertEquals(2, respuesta.getIdConductor());
        assertEquals("ABC123", respuesta.getPlaca());
        assertEquals("Chevrolet", respuesta.getMarca());
    }

    @Test
    void placaRepetidaSeRechaza() {
        when(vehiculoRepository.existsByPlaca("ABC123")).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> vehiculoService.crear(2, request("ABC123", "Renault", "Kwid", "Rojo")));
        verify(vehiculoRepository, never()).save(any());
    }

    @Test
    void campoVacioSeRechaza() {
        assertThrows(ValidacionException.class,
                () -> vehiculoService.crear(2, request("ABC123", " ", "Spark", "Blanco")));
        assertThrows(ValidacionException.class,
                () -> vehiculoService.crear(2, request(null, "Chevrolet", "Spark", "Blanco")));
        verify(vehiculoRepository, never()).save(any());
    }

    @Test
    void campoMasLargoQueLaColumnaSeRechaza() {
        // placa es VARCHAR(10)
        assertThrows(ValidacionException.class,
                () -> vehiculoService.crear(2, request("ABCDEFGHIJK", "Chevrolet", "Spark", "Blanco")));
    }

    @Test
    void conductorSoloVeSusVehiculos() {
        when(vehiculoRepository.findByIdConductor(2)).thenReturn(List.of(vehiculo(1, 2)));

        List<VehiculoResponseDTO> lista = vehiculoService.listar(2, "conductor");

        assertEquals(1, lista.size());
        verify(vehiculoRepository, never()).findAll();
    }

    @Test
    void administradorVeTodos() {
        when(vehiculoRepository.findAll()).thenReturn(List.of(vehiculo(1, 2), vehiculo(2, 5)));

        List<VehiculoResponseDTO> lista = vehiculoService.listar(3, "administrador");

        assertEquals(2, lista.size());
        verify(vehiculoRepository, never()).findByIdConductor(any());
    }

    private VehiculoRequestDTO request(String placa, String marca, String modelo, String color) {
        VehiculoRequestDTO request = new VehiculoRequestDTO();
        request.setPlaca(placa);
        request.setMarca(marca);
        request.setModelo(modelo);
        request.setColor(color);
        return request;
    }

    private Vehiculo vehiculo(Integer id, Integer idConductor) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setIdVehiculo(id);
        vehiculo.setIdConductor(idConductor);
        vehiculo.setPlaca("P" + id);
        return vehiculo;
    }
}
