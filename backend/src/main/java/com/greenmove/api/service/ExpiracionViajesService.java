package com.greenmove.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greenmove.api.repository.ViajeRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Cancela automáticamente los viajes que siguen en estado solicitado pasados
 * viajes.expiracion-minutos minutos desde su creación (por defecto 10).
 * Corre cada minuto; el pasajero debe solicitar un viaje nuevo.
 */
@Service
@Slf4j
public class ExpiracionViajesService {

    private final ViajeRepository viajeRepository;
    private final int minutos;

    public ExpiracionViajesService(ViajeRepository viajeRepository,
            @Value("${viajes.expiracion-minutos:10}") int minutos) {
        if (minutos < 1) {
            throw new IllegalStateException("viajes.expiracion-minutos debe ser 1 o más (valor: " + minutos + ")");
        }
        this.viajeRepository = viajeRepository;
        this.minutos = minutos;
    }

    /**
     * @return cantidad de viajes cancelados en esta pasada
     */
    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT1M")
    @Transactional
    public int expirarSolicitados() {
        int cancelados = viajeRepository.cancelarSolicitadosVencidos(minutos);
        if (cancelados > 0) {
            log.info("Se cancelaron {} viaje(s) solicitado(s) con más de {} minutos sin aceptar", cancelados, minutos);
        }
        return cancelados;
    }
}
