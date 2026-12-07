package com.greenmove.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.greenmove.api.dto.MetricasResponseDTO;
import com.greenmove.api.enums.EstadoPago;
import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.repository.PagoRepository;
import com.greenmove.api.repository.ViajeRepository;

@ExtendWith(MockitoExtension.class)
class MetricasServiceTest {

    @Mock
    private ViajeRepository viajeRepository;

    @Mock
    private PagoRepository pagoRepository;

    @InjectMocks
    private MetricasService metricasService;

    @Test
    void metricasConLosDatosDePrueba() {
        when(viajeRepository.contarPorEstado())
                .thenReturn(List.<Object[]>of(new Object[] { EstadoViaje.FINALIZADO, 1L }));
        when(pagoRepository.sumarMontos(EstadoPago.PAGADO)).thenReturn(new BigDecimal("8400.00"));
        when(viajeRepository.promedioCalificacion()).thenReturn(5.0);
        when(viajeRepository.contarPorConductor())
                .thenReturn(List.<Object[]>of(new Object[] { 2, "Carlos Rojas", 1L }));

        MetricasResponseDTO metricas = metricasService.obtener();

        assertEquals(Map.of("solicitado", 0L, "aceptado", 0L, "en_curso", 0L, "finalizado", 1L, "cancelado", 0L),
                metricas.getViajesPorEstado());
        assertEquals(new BigDecimal("8400.00"), metricas.getIngresosTotales());
        assertEquals(5.0, metricas.getCalificacionPromedio());
        assertEquals(1, metricas.getViajesPorConductor().size());
        assertEquals(2, metricas.getViajesPorConductor().get(0).getIdConductor());
        assertEquals("Carlos Rojas", metricas.getViajesPorConductor().get(0).getNombre());
        assertEquals(1L, metricas.getViajesPorConductor().get(0).getViajes());
    }

    @Test
    void losEstadosSalenTodosYEnElOrdenDelViaje() {
        when(viajeRepository.contarPorEstado()).thenReturn(List.of(
                new Object[] { EstadoViaje.CANCELADO, 2L },
                new Object[] { EstadoViaje.EN_CURSO, 3L }));
        when(pagoRepository.sumarMontos(EstadoPago.PAGADO)).thenReturn(BigDecimal.ZERO);

        Map<String, Long> porEstado = metricasService.obtener().getViajesPorEstado();

        assertEquals(List.of("solicitado", "aceptado", "en_curso", "finalizado", "cancelado"),
                List.copyOf(porEstado.keySet()));
        assertEquals(3L, porEstado.get("en_curso"));
        assertEquals(2L, porEstado.get("cancelado"));
        assertEquals(0L, porEstado.get("solicitado"));
    }

    @Test
    void sinViajesNiPagosTodoQuedaEnCero() {
        when(viajeRepository.contarPorEstado()).thenReturn(List.of());
        when(pagoRepository.sumarMontos(EstadoPago.PAGADO)).thenReturn(BigDecimal.ZERO);
        when(viajeRepository.promedioCalificacion()).thenReturn(null);
        when(viajeRepository.contarPorConductor()).thenReturn(List.of());

        MetricasResponseDTO metricas = metricasService.obtener();

        assertTrue(metricas.getViajesPorEstado().values().stream().allMatch(total -> total == 0L));
        assertEquals(5, metricas.getViajesPorEstado().size());
        assertEquals(BigDecimal.ZERO, metricas.getIngresosTotales());
        assertNull(metricas.getCalificacionPromedio());
        assertTrue(metricas.getViajesPorConductor().isEmpty());
    }

    @Test
    void elPromedioSeRedondeaADosDecimales() {
        when(viajeRepository.contarPorEstado()).thenReturn(List.of());
        when(pagoRepository.sumarMontos(EstadoPago.PAGADO)).thenReturn(BigDecimal.ZERO);
        when(viajeRepository.promedioCalificacion()).thenReturn(13.0 / 3); // 4.3333...

        assertEquals(4.33, metricasService.obtener().getCalificacionPromedio());
    }

    @Test
    void ingresosSoloCuentanPagosPagados() {
        when(viajeRepository.contarPorEstado()).thenReturn(List.of());
        when(pagoRepository.sumarMontos(EstadoPago.PAGADO)).thenReturn(new BigDecimal("15000.00"));

        assertEquals(new BigDecimal("15000.00"), metricasService.obtener().getIngresosTotales());
    }
}
