package com.greenmove.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import com.greenmove.api.config.SchedulingConfig;
import com.greenmove.api.repository.ViajeRepository;

class ExpiracionViajesServiceTest {

    private final ViajeRepository viajeRepository = mock(ViajeRepository.class);

    @Test
    void llamaAlUpdateConLosMinutosConfigurados() {
        when(viajeRepository.cancelarSolicitadosVencidos(10)).thenReturn(2);

        int cancelados = new ExpiracionViajesService(viajeRepository, 10).expirarSolicitados();

        assertEquals(2, cancelados);
        verify(viajeRepository).cancelarSolicitadosVencidos(10);
    }

    @Test
    void usaOtroValorSiSeConfigura() {
        new ExpiracionViajesService(viajeRepository, 3).expirarSolicitados();

        verify(viajeRepository).cancelarSolicitadosVencidos(3);
    }

    @Test
    void sinViajesVencidosNoCancelaNada() {
        when(viajeRepository.cancelarSolicitadosVencidos(10)).thenReturn(0);

        assertEquals(0, new ExpiracionViajesService(viajeRepository, 10).expirarSolicitados());
    }

    @Test
    void minutosMenoresQueUnoNoSePermiten() {
        // Con 0 o negativo se cancelarían todos los viajes recién solicitados
        assertThrows(IllegalStateException.class, () -> new ExpiracionViajesService(viajeRepository, 0));
        assertThrows(IllegalStateException.class, () -> new ExpiracionViajesService(viajeRepository, -5));
    }

    @Test
    void correCadaMinutoYElSchedulingEstaActivo() throws Exception {
        Scheduled scheduled = ExpiracionViajesService.class.getMethod("expirarSolicitados")
                .getAnnotation(Scheduled.class);
        assertNotNull(scheduled);
        assertEquals("PT1M", scheduled.fixedDelayString());
        assertNotNull(SchedulingConfig.class.getAnnotation(EnableScheduling.class));
    }

    @Test
    void laPropiedadTieneDiezMinutosPorDefecto() throws Exception {
        String yaml = Files.readString(Path.of("src", "main", "resources", "application.yaml"));
        assertTrue(yaml.contains("expiracion-minutos: ${VIAJES_EXPIRACION_MINUTOS:10}"));
    }
}
