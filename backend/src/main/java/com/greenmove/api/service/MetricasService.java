package com.greenmove.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greenmove.api.dto.MetricasResponseDTO;
import com.greenmove.api.dto.ViajesPorConductorDTO;
import com.greenmove.api.enums.EstadoPago;
import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.repository.PagoRepository;
import com.greenmove.api.repository.ViajeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MetricasService {

    private final ViajeRepository viajeRepository;
    private final PagoRepository pagoRepository;

    /**
     * Métricas para el administrador: viajes por estado (todos los estados, 0 si no hay),
     * ingresos (suma de pagos pagados), calificación promedio y viajes por conductor.
     */
    @Transactional(readOnly = true)
    public MetricasResponseDTO obtener() {
        MetricasResponseDTO metricas = new MetricasResponseDTO();
        metricas.setViajesPorEstado(viajesPorEstado());
        metricas.setIngresosTotales(pagoRepository.sumarMontos(EstadoPago.PAGADO));
        metricas.setCalificacionPromedio(redondear(viajeRepository.promedioCalificacion()));
        metricas.setViajesPorConductor(viajeRepository.contarPorConductor().stream()
                .map(fila -> new ViajesPorConductorDTO((Integer) fila[0], (String) fila[1], (Long) fila[2]))
                .toList());
        return metricas;
    }

    private Map<String, Long> viajesPorEstado() {
        // Se parte de todos los estados en 0 para que siempre aparezcan, en el orden del viaje
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (EstadoViaje estado : EstadoViaje.values()) {
            conteo.put(estado.getValor(), 0L);
        }
        List<Object[]> filas = viajeRepository.contarPorEstado();
        for (Object[] fila : filas) {
            conteo.put(((EstadoViaje) fila[0]).getValor(), (Long) fila[1]);
        }
        return conteo;
    }

    private Double redondear(Double promedio) {
        return promedio == null ? null : BigDecimal.valueOf(promedio).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
