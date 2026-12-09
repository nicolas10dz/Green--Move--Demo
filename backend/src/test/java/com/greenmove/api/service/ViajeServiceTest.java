package com.greenmove.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.greenmove.api.dto.AceptarViajeRequestDTO;
import com.greenmove.api.dto.CalificacionRequestDTO;
import com.greenmove.api.dto.NotificacionDTO;
import com.greenmove.api.dto.ViajeRequestDTO;
import com.greenmove.api.dto.ViajeResponseDTO;
import com.greenmove.api.entity.Usuario;
import com.greenmove.api.entity.Vehiculo;
import com.greenmove.api.entity.Viaje;
import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.SinPermisoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.TarifaRepository;
import com.greenmove.api.repository.UsuarioRepository;
import com.greenmove.api.repository.VehiculoRepository;
import com.greenmove.api.repository.ViajeRepository;

import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
class ViajeServiceTest {

    @Mock
    private ViajeRepository viajeRepository;

    @Mock
    private TarifaRepository tarifaRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ViajeService viajeService;

    // ---------- T8: solicitar ----------

    @Test
    void solicitarCreaElViajeSolicitadoConElPrecioDelProcedimiento() {
        when(tarifaRepository.findFirstByActivaTrue()).thenReturn(Optional.of(TarifaServiceTest.tarifa(1, true)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> {
            Viaje guardado = invocacion.getArgument(0);
            guardado.setIdViaje(10);
            return guardado;
        });
        // Simula lo que deja la base después de calcular_precio_viaje(10, 4.5)
        doAnswer(invocacion -> {
            Viaje enBase = invocacion.getArgument(0);
            enBase.setPrecio(new BigDecimal("8400.00"));
            enBase.setFecha(LocalDateTime.of(2026, 12, 5, 10, 0));
            return null;
        }).when(entityManager).refresh(any(Viaje.class));

        ViajeResponseDTO viaje = viajeService.solicitar(1, request("Unicentro", "Parque de la Vida", "4.5"));

        assertEquals(10, viaje.getIdViaje());
        assertEquals(1, viaje.getIdPasajero());
        assertEquals(1, viaje.getIdTarifa());
        assertNull(viaje.getIdConductor());
        assertNull(viaje.getIdVehiculo());
        assertEquals("solicitado", viaje.getEstado());
        assertEquals(new BigDecimal("4.5"), viaje.getDistanciaKm());
        assertEquals(new BigDecimal("8400.00"), viaje.getPrecio());
        assertNotNull(viaje.getFecha());

        InOrder orden = inOrder(viajeRepository, entityManager);
        orden.verify(viajeRepository).save(any(Viaje.class));
        orden.verify(viajeRepository).calcularPrecioViaje(10, new BigDecimal("4.5"));
        orden.verify(entityManager).refresh(any(Viaje.class));
    }

    @Test
    void solicitarSinTarifaActivaSeRechazaConConflicto() {
        when(tarifaRepository.findFirstByActivaTrue()).thenReturn(Optional.empty());

        assertThrows(ConflictoException.class,
                () -> viajeService.solicitar(1, request("A", "B", "4.5")));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void distanciaCeroONegativaSeRechaza() {
        assertThrows(ValidacionException.class, () -> viajeService.solicitar(1, request("A", "B", "0")));
        assertThrows(ValidacionException.class, () -> viajeService.solicitar(1, request("A", "B", "-3")));
        assertThrows(ValidacionException.class, () -> viajeService.solicitar(1, request("A", "B", null)));
        verify(viajeRepository, never()).save(any());
        verify(viajeRepository, never()).calcularPrecioViaje(any(), any());
    }

    @Test
    void distanciaQueNoCabeEnLaColumnaSeRechaza() {
        // distancia_km es DECIMAL(6,2)
        assertThrows(ValidacionException.class, () -> viajeService.solicitar(1, request("A", "B", "10000")));
    }

    @Test
    void origenODestinoVacioSeRechaza() {
        assertThrows(ValidacionException.class, () -> viajeService.solicitar(1, request(" ", "B", "4.5")));
        assertThrows(ValidacionException.class, () -> viajeService.solicitar(1, request("A", null, "4.5")));
        verify(viajeRepository, never()).save(any());
    }

    // ---------- T9: listar, disponibles y detalle ----------

    @Test
    void pasajeroSoloVeSusViajes() {
        when(viajeRepository.findByIdPasajeroOrderByIdViajeDesc(1))
                .thenReturn(List.of(viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

        List<ViajeResponseDTO> viajes = viajeService.listar(1, "pasajero", null, null);

        assertEquals(1, viajes.size());
        verify(viajeRepository, never()).findAllByOrderByIdViajeDesc();
    }

    @Test
    void conductorVeLosViajesAsignados() {
        when(viajeRepository.findByIdConductorOrderByIdViajeDesc(2))
                .thenReturn(List.of(viaje(1, 1, 2, EstadoViaje.FINALIZADO), viaje(2, 4, 2, EstadoViaje.ACEPTADO)));

        assertEquals(2, viajeService.listar(2, "conductor", null, null).size());
        verify(viajeRepository, never()).findAllByOrderByIdViajeDesc();
    }

    @Test
    void administradorVeTodos() {
        when(viajeRepository.findAllByOrderByIdViajeDesc())
                .thenReturn(List.of(viaje(1, 1, 2, EstadoViaje.FINALIZADO), viaje(2, 4, null, EstadoViaje.SOLICITADO)));

        assertEquals(2, viajeService.listar(3, "administrador", null, null).size());
    }

    @Test
    void administradorFiltraPorUsuarioComoPasajeroOConductor() {
        when(viajeRepository.findByIdPasajeroOrIdConductorOrderByIdViajeDesc(2, 2))
                .thenReturn(List.of(viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

        assertEquals(1, viajeService.listar(3, "administrador", null, 2).size());
        verify(viajeRepository, never()).findAllByOrderByIdViajeDesc();
    }

    @Test
    void filtroPorEstado() {
        when(viajeRepository.findAllByOrderByIdViajeDesc())
                .thenReturn(List.of(viaje(1, 1, 2, EstadoViaje.EN_CURSO), viaje(2, 4, null, EstadoViaje.SOLICITADO)));

        List<ViajeResponseDTO> viajes = viajeService.listar(3, "administrador", "en_curso", null);

        assertEquals(1, viajes.size());
        assertEquals("en_curso", viajes.get(0).getEstado());
    }

    @Test
    void estadoNoValidoSeRechaza() {
        assertThrows(ValidacionException.class, () -> viajeService.listar(1, "pasajero", "EN_CURSO", null));
        assertThrows(ValidacionException.class, () -> viajeService.listar(1, "pasajero", "volando", null));
    }

    @Test
    void soloElAdministradorFiltraPorUsuario() {
        assertThrows(SinPermisoException.class, () -> viajeService.listar(1, "pasajero", null, 4));
        assertThrows(SinPermisoException.class, () -> viajeService.listar(2, "conductor", null, 1));
    }

    @Test
    void disponiblesSonLosSolicitados() {
        when(viajeRepository.findByEstadoOrderByIdViajeAsc(EstadoViaje.SOLICITADO))
                .thenReturn(List.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));

        List<ViajeResponseDTO> viajes = viajeService.disponibles();

        assertEquals(1, viajes.size());
        assertEquals("solicitado", viajes.get(0).getEstado());
    }

    @Test
    void detalleLoVenElPasajeroElConductorYElAdministrador() {
        when(viajeRepository.findById(1)).thenReturn(Optional.of(viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

        assertEquals(1, viajeService.detalle(1, 1, "pasajero").getIdViaje());
        assertEquals(1, viajeService.detalle(1, 2, "conductor").getIdViaje());
        assertEquals(1, viajeService.detalle(1, 3, "administrador").getIdViaje());
    }

    @Test
    void detalleDeViajeAjenoSeRechaza() {
        when(viajeRepository.findById(1)).thenReturn(Optional.of(viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

        assertThrows(SinPermisoException.class, () -> viajeService.detalle(1, 4, "pasajero"));
        assertThrows(SinPermisoException.class, () -> viajeService.detalle(1, 5, "conductor"));
    }

    @Test
    void conductorVeElDetalleDeUnViajeSolicitado() {
        when(viajeRepository.findById(5)).thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));

        assertEquals("solicitado", viajeService.detalle(5, 2, "conductor").getEstado());
    }

    @Test
    void detalleDeViajeQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> viajeService.detalle(99, 3, "administrador"));
    }

    // ---------- T10: aceptar ----------

    @Test
    void conductorAceptaUnViajeSolicitadoConSuVehiculo() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));
        when(vehiculoRepository.findById(1)).thenReturn(Optional.of(vehiculo(1, 2)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ViajeResponseDTO viaje = viajeService.aceptar(5, 2, aceptar(1));

        assertEquals("aceptado", viaje.getEstado());
        assertEquals(2, viaje.getIdConductor());
        assertEquals(1, viaje.getIdVehiculo());
    }

    @Test
    void aceptarConVehiculoDeOtroConductorSeRechaza() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));
        when(vehiculoRepository.findById(1)).thenReturn(Optional.of(vehiculo(1, 2)));

        assertThrows(SinPermisoException.class, () -> viajeService.aceptar(5, 7, aceptar(1)));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void aceptarUnViajeQueNoEstaSolicitadoSeRechaza() {
        for (EstadoViaje estado : List.of(EstadoViaje.ACEPTADO, EstadoViaje.EN_CURSO, EstadoViaje.FINALIZADO,
                EstadoViaje.CANCELADO)) {
            when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 9, estado)));

            assertThrows(ConflictoException.class, () -> viajeService.aceptar(5, 2, aceptar(1)));
        }
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void elSegundoConductorQueAceptaRecibeConflicto() {
        // El FOR UPDATE hace que el segundo conductor espere y luego lea el viaje ya aceptado
        Viaje enBase = viaje(5, 1, null, EstadoViaje.SOLICITADO);
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(enBase));
        when(vehiculoRepository.findById(1)).thenReturn(Optional.of(vehiculo(1, 2)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        viajeService.aceptar(5, 2, aceptar(1));

        assertThrows(ConflictoException.class, () -> viajeService.aceptar(5, 7, aceptar(3)));
        assertEquals(2, enBase.getIdConductor());
        assertEquals(1, enBase.getIdVehiculo());
        verify(viajeRepository, times(1)).save(any());
    }

    @Test
    void aceptarViajeOVehiculoQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findByIdParaActualizar(99)).thenReturn(Optional.empty());
        assertThrows(NoEncontradoException.class, () -> viajeService.aceptar(99, 2, aceptar(1)));

        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));
        when(vehiculoRepository.findById(88)).thenReturn(Optional.empty());
        assertThrows(NoEncontradoException.class, () -> viajeService.aceptar(5, 2, aceptar(88)));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void aceptarSinVehiculoSeRechaza() {
        assertThrows(ValidacionException.class, () -> viajeService.aceptar(5, 2, aceptar(null)));
        verify(viajeRepository, never()).findByIdParaActualizar(any());
    }

    // ---------- Spec 005 T3: correo al aceptar ----------

    @Test
    void aceptarEnviaCorreoAlPasajeroDespuesDeGuardar() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));
        when(vehiculoRepository.findById(1)).thenReturn(Optional.of(vehiculo(1, 2)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "Ana", "ana@correo.com")));
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(usuario(2, "Carlos", "carlos@correo.com")));
        when(notificationService.enviar(any(), any(), any()))
                .thenReturn(new NotificacionDTO(true, "Correo enviado a ana@correo.com"));

        ViajeResponseDTO viaje = viajeService.aceptar(5, 2, aceptar(1));

        InOrder orden = inOrder(viajeRepository, notificationService);
        orden.verify(viajeRepository).save(any(Viaje.class));
        orden.verify(notificationService).enviar("ana@correo.com", "Tu viaje fue aceptado",
                "Tu viaje de Unicentro a Parque de la Vida fue aceptado por Carlos.");
        assertEquals("aceptado", viaje.getEstado());
        assertTrue(viaje.getNotificacion().isEnviado());
        assertEquals("Correo enviado a ana@correo.com", viaje.getNotificacion().getMensaje());
    }

    @Test
    void siElCorreoFallaElViajeIgualQuedaAceptado() {
        Viaje enBase = viaje(5, 1, null, EstadoViaje.SOLICITADO);
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(enBase));
        when(vehiculoRepository.findById(1)).thenReturn(Optional.of(vehiculo(1, 2)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "Ana", "ana@correo.com")));
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(usuario(2, "Carlos", "carlos@correo.com")));
        when(notificationService.enviar(any(), any(), any())).thenReturn(
                new NotificacionDTO(false, "No se pudo enviar el correo: el servicio de correos no respondió"));

        ViajeResponseDTO viaje = viajeService.aceptar(5, 2, aceptar(1));

        verify(viajeRepository).save(enBase);
        assertEquals(EstadoViaje.ACEPTADO, enBase.getEstado());
        assertEquals("aceptado", viaje.getEstado());
        assertFalse(viaje.getNotificacion().isEnviado());
        assertEquals("No se pudo enviar el correo: el servicio de correos no respondió",
                viaje.getNotificacion().getMensaje());
    }

    @Test
    void aceptarRechazadoNoEnviaCorreo() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, 9, EstadoViaje.ACEPTADO)));

        assertThrows(ConflictoException.class, () -> viajeService.aceptar(5, 2, aceptar(1)));
        verifyNoInteractions(notificationService);
    }

    // ---------- T11: iniciar y finalizar ----------

    @Test
    void conductorIniciaUnViajeAceptado() {
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.ACEPTADO)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals("en_curso", viajeService.iniciar(5, 2).getEstado());
    }

    @Test
    void conductorFinalizaUnViajeEnCurso() {
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.EN_CURSO)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals("finalizado", viajeService.finalizar(5, 2).getEstado());
    }

    @Test
    void iniciarSinEstarAceptadoSeRechaza() {
        for (EstadoViaje estado : List.of(EstadoViaje.SOLICITADO, EstadoViaje.EN_CURSO, EstadoViaje.FINALIZADO,
                EstadoViaje.CANCELADO)) {
            when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, estado)));

            assertThrows(ConflictoException.class, () -> viajeService.iniciar(5, 2));
        }
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void finalizarSaltandoseElInicioSeRechaza() {
        for (EstadoViaje estado : List.of(EstadoViaje.SOLICITADO, EstadoViaje.ACEPTADO, EstadoViaje.FINALIZADO,
                EstadoViaje.CANCELADO)) {
            when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, estado)));

            assertThrows(ConflictoException.class, () -> viajeService.finalizar(5, 2));
        }
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void otroConductorNoIniciaNiFinaliza() {
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.ACEPTADO)));
        assertThrows(SinPermisoException.class, () -> viajeService.iniciar(5, 7));

        when(viajeRepository.findByIdParaActualizar(6)).thenReturn(Optional.of(viaje(6, 1, 2, EstadoViaje.EN_CURSO)));
        assertThrows(SinPermisoException.class, () -> viajeService.finalizar(6, 7));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void iniciarOFinalizarViajeQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findByIdParaActualizar(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> viajeService.iniciar(99, 2));
        assertThrows(NoEncontradoException.class, () -> viajeService.finalizar(99, 2));
    }

    // ---------- Spec 005 T4: correo al finalizar ----------

    @Test
    void finalizarEnviaCorreoAlPasajeroConOrigenDestinoYPrecio() {
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.EN_CURSO)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "Ana", "ana@correo.com")));
        when(notificationService.enviar(any(), any(), any()))
                .thenReturn(new NotificacionDTO(true, "Correo enviado a ana@correo.com"));

        ViajeResponseDTO viaje = viajeService.finalizar(5, 2);

        InOrder orden = inOrder(viajeRepository, notificationService);
        orden.verify(viajeRepository).save(any(Viaje.class));
        orden.verify(notificationService).enviar("ana@correo.com", "Tu viaje finalizó",
                "Tu viaje de Unicentro a Parque de la Vida finalizó. Precio: 8400.00.");
        assertEquals("finalizado", viaje.getEstado());
        assertTrue(viaje.getNotificacion().isEnviado());
    }

    @Test
    void siElCorreoFallaElViajeIgualQuedaFinalizado() {
        Viaje enBase = viaje(5, 1, 2, EstadoViaje.EN_CURSO);
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(enBase));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "Ana", "ana@correo.com")));
        when(notificationService.enviar(any(), any(), any()))
                .thenReturn(new NotificacionDTO(false, "No se pudo enviar el correo (el Worker respondió 502)"));

        ViajeResponseDTO viaje = viajeService.finalizar(5, 2);

        verify(viajeRepository).save(enBase);
        assertEquals(EstadoViaje.FINALIZADO, enBase.getEstado());
        assertEquals("finalizado", viaje.getEstado());
        assertFalse(viaje.getNotificacion().isEnviado());
        assertEquals("No se pudo enviar el correo (el Worker respondió 502)", viaje.getNotificacion().getMensaje());
    }

    @Test
    void finalizarRechazadoEIniciarNoEnvianCorreo() {
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.ACEPTADO)));
        assertThrows(ConflictoException.class, () -> viajeService.finalizar(5, 2));

        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        assertNull(viajeService.iniciar(5, 2).getNotificacion());
        verifyNoInteractions(notificationService);
    }

    // ---------- T12: cancelar ----------

    @Test
    void pasajeroCancelaUnViajeSolicitado() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals("cancelado", viajeService.cancelar(5, 1, "pasajero").getEstado());
    }

    @Test
    void pasajeroOConductorCancelanUnViajeAceptadoOEnCurso() {
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.ACEPTADO)));
        assertEquals("cancelado", viajeService.cancelar(5, 1, "pasajero").getEstado());

        when(viajeRepository.findByIdParaActualizar(6)).thenReturn(Optional.of(viaje(6, 1, 2, EstadoViaje.ACEPTADO)));
        assertEquals("cancelado", viajeService.cancelar(6, 2, "conductor").getEstado());

        when(viajeRepository.findByIdParaActualizar(7)).thenReturn(Optional.of(viaje(7, 1, 2, EstadoViaje.EN_CURSO)));
        assertEquals("cancelado", viajeService.cancelar(7, 2, "conductor").getEstado());
    }

    @Test
    void cancelarUnViajeFinalizadoSeRechaza() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.FINALIZADO)));

        assertThrows(ConflictoException.class, () -> viajeService.cancelar(5, 1, "pasajero"));
        assertThrows(ConflictoException.class, () -> viajeService.cancelar(5, 2, "conductor"));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void cancelarUnViajeYaCanceladoSeRechaza() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.CANCELADO)));

        assertThrows(ConflictoException.class, () -> viajeService.cancelar(5, 1, "pasajero"));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void quienNoEsDelViajeNoLoCancela() {
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.ACEPTADO)));

        assertThrows(SinPermisoException.class, () -> viajeService.cancelar(5, 4, "pasajero"));
        assertThrows(SinPermisoException.class, () -> viajeService.cancelar(5, 7, "conductor"));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void conductorNoCancelaUnViajeSolicitadoQueNoAcepto() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, null, EstadoViaje.SOLICITADO)));

        assertThrows(SinPermisoException.class, () -> viajeService.cancelar(5, 2, "conductor"));
    }

    @Test
    void cancelarViajeQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findByIdParaActualizar(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> viajeService.cancelar(99, 1, "pasajero"));
    }

    // ---------- T13: calificar ----------

    @Test
    void pasajeroCalificaUnViajeFinalizado() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.FINALIZADO)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ViajeResponseDTO viaje = viajeService.calificar(5, 1, calificacion(5, "  Excelente servicio  "));

        assertEquals(5, viaje.getCalificacion());
        assertEquals("Excelente servicio", viaje.getComentario());
    }

    @Test
    void comentarioEsOpcional() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.FINALIZADO)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ViajeResponseDTO viaje = viajeService.calificar(5, 1, calificacion(1, " "));

        assertEquals(1, viaje.getCalificacion());
        assertNull(viaje.getComentario());
    }

    @Test
    void calificacionFueraDeRangoSeRechaza() {
        for (Integer valor : new Integer[] { 0, 6, -1, null }) {
            assertThrows(ValidacionException.class, () -> viajeService.calificar(5, 1, calificacion(valor, null)));
        }
        verify(viajeRepository, never()).findByIdParaActualizar(any());
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void comentarioMasLargoQueLaColumnaSeRechaza() {
        assertThrows(ValidacionException.class,
                () -> viajeService.calificar(5, 1, calificacion(4, "x".repeat(256))));
    }

    @Test
    void calificarUnViajeNoFinalizadoSeRechaza() {
        for (EstadoViaje estado : List.of(EstadoViaje.SOLICITADO, EstadoViaje.ACEPTADO, EstadoViaje.EN_CURSO,
                EstadoViaje.CANCELADO)) {
            when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(viaje(5, 1, 2, estado)));

            assertThrows(ConflictoException.class, () -> viajeService.calificar(5, 1, calificacion(5, null)));
        }
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void calificarElViajeDeOtroPasajeroSeRechaza() {
        when(viajeRepository.findByIdParaActualizar(5))
                .thenReturn(Optional.of(viaje(5, 1, 2, EstadoViaje.FINALIZADO)));

        assertThrows(SinPermisoException.class, () -> viajeService.calificar(5, 4, calificacion(5, null)));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void calificarPorSegundaVezSeRechaza() {
        Viaje calificado = viaje(5, 1, 2, EstadoViaje.FINALIZADO);
        calificado.setCalificacion(4);
        when(viajeRepository.findByIdParaActualizar(5)).thenReturn(Optional.of(calificado));

        assertThrows(ConflictoException.class, () -> viajeService.calificar(5, 1, calificacion(5, "otra vez")));
        assertEquals(4, calificado.getCalificacion());
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void calificarViajeQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findByIdParaActualizar(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> viajeService.calificar(99, 1, calificacion(5, null)));
    }

    // ---------- utilidades ----------

    private CalificacionRequestDTO calificacion(Integer valor, String comentario) {
        CalificacionRequestDTO request = new CalificacionRequestDTO();
        request.setCalificacion(valor);
        request.setComentario(comentario);
        return request;
    }

    private AceptarViajeRequestDTO aceptar(Integer idVehiculo) {
        AceptarViajeRequestDTO request = new AceptarViajeRequestDTO();
        request.setIdVehiculo(idVehiculo);
        return request;
    }

    static Usuario usuario(Integer id, String nombre, String correo) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        return usuario;
    }

    private Vehiculo vehiculo(Integer id, Integer idConductor) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setIdVehiculo(id);
        vehiculo.setIdConductor(idConductor);
        vehiculo.setPlaca("ABC123");
        return vehiculo;
    }

    private ViajeRequestDTO request(String origen, String destino, String distancia) {
        ViajeRequestDTO request = new ViajeRequestDTO();
        request.setOrigen(origen);
        request.setDestino(destino);
        request.setDistanciaKm(distancia == null ? null : new BigDecimal(distancia));
        return request;
    }

    static Viaje viaje(Integer id, Integer idPasajero, Integer idConductor, EstadoViaje estado) {
        Viaje viaje = new Viaje();
        viaje.setIdViaje(id);
        viaje.setIdPasajero(idPasajero);
        viaje.setIdConductor(idConductor);
        viaje.setIdTarifa(1);
        viaje.setOrigen("Unicentro");
        viaje.setDestino("Parque de la Vida");
        viaje.setDistanciaKm(new BigDecimal("4.50"));
        viaje.setPrecio(new BigDecimal("8400.00"));
        viaje.setEstado(estado);
        return viaje;
    }
}
