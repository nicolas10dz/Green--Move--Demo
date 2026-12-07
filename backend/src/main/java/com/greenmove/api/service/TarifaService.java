package com.greenmove.api.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greenmove.api.dto.TarifaRequestDTO;
import com.greenmove.api.dto.TarifaResponseDTO;
import com.greenmove.api.entity.Tarifa;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.TarifaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TarifaService {

    private final TarifaRepository tarifaRepository;

    public List<TarifaResponseDTO> listar() {
        return tarifaRepository.findAll().stream().map(TarifaResponseDTO::from).toList();
    }

    /**
     * @throws NoEncontradoException si no hay ninguna tarifa activa
     */
    public TarifaResponseDTO obtenerActiva() {
        return tarifaRepository.findFirstByActivaTrue()
                .map(TarifaResponseDTO::from)
                .orElseThrow(() -> new NoEncontradoException("No hay una tarifa activa"));
    }

    /**
     * Crea una tarifa inactiva. Para usarla hay que activarla (así siempre hay una sola activa).
     *
     * @throws ValidacionException si falta un dato o un valor es negativo
     */
    public TarifaResponseDTO crear(TarifaRequestDTO request) {
        Tarifa tarifa = new Tarifa();
        aplicarDatos(tarifa, request);
        tarifa.setActiva(false);
        return TarifaResponseDTO.from(tarifaRepository.save(tarifa));
    }

    /**
     * Edita nombre y valores de una tarifa. No cambia si está activa.
     *
     * @throws NoEncontradoException si la tarifa no existe
     * @throws ValidacionException   si falta un dato o un valor es negativo
     */
    public TarifaResponseDTO editar(Integer idTarifa, TarifaRequestDTO request) {
        Tarifa tarifa = buscar(idTarifa);
        aplicarDatos(tarifa, request);
        return TarifaResponseDTO.from(tarifaRepository.save(tarifa));
    }

    /**
     * Activa una tarifa y desactiva las demás, para que siempre haya una sola activa.
     * Es transaccional: si algo falla, no queda ninguna a medias.
     *
     * @throws NoEncontradoException si la tarifa no existe
     */
    @Transactional
    public TarifaResponseDTO activar(Integer idTarifa) {
        Tarifa tarifa = buscar(idTarifa);

        List<Tarifa> activas = tarifaRepository.findByActivaTrue();
        for (Tarifa otra : activas) {
            if (!otra.getIdTarifa().equals(idTarifa)) {
                otra.setActiva(false);
            }
        }
        tarifaRepository.saveAll(activas);

        tarifa.setActiva(true);
        return TarifaResponseDTO.from(tarifaRepository.save(tarifa));
    }

    private Tarifa buscar(Integer idTarifa) {
        return tarifaRepository.findById(idTarifa)
                .orElseThrow(() -> new NoEncontradoException("Tarifa no encontrada"));
    }

    private void aplicarDatos(Tarifa tarifa, TarifaRequestDTO request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new ValidacionException("El campo nombre es obligatorio");
        }
        String nombre = request.getNombre().trim();
        if (nombre.length() > 50) {
            throw new ValidacionException("El campo nombre admite máximo 50 caracteres");
        }
        tarifa.setNombre(nombre);
        tarifa.setTarifaBase(noNegativo(request.getTarifaBase(), "tarifaBase"));
        tarifa.setValorKm(noNegativo(request.getValorKm(), "valorKm"));
        tarifa.setTarifaMinima(noNegativo(request.getTarifaMinima(), "tarifaMinima"));
    }

    private BigDecimal noNegativo(BigDecimal valor, String campo) {
        if (valor == null) {
            throw new ValidacionException("El campo " + campo + " es obligatorio");
        }
        if (valor.signum() < 0) {
            throw new ValidacionException("El campo " + campo + " no puede ser negativo");
        }
        return valor;
    }
}
