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

import com.greenmove.api.dto.NotificacionDTO;
import com.greenmove.api.dto.PagoRequestDTO;
import com.greenmove.api.dto.PagoResponseDTO;
import com.greenmove.api.entity.Pago;
import com.greenmove.api.enums.EstadoPago;
import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.enums.MetodoPago;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.SinPermisoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.PagoRepository;
import com.greenmove.api.repository.UsuarioRepository;
import com.greenmove.api.repository.ViajeRepository;

import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private ViajeRepository viajeRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PagoService pagoService;

    // ---------- registrar ----------

    @Test
    void pagarUnViajeFinalizadoCreaElPagoConElPrecioDelViaje() {
        when(viajeRepository.findByIdParaActualizar(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.existsByIdViaje(1)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> {
            Pago guardado = invocacion.getArgument(0);
            guardado.setIdPago(1);
            return guardado;
        });
        doAnswer(invocacion -> {
            Pago enBase = invocacion.getArgument(0);
            enBase.setFechaPago(LocalDateTime.of(2026, 12, 6, 10, 30));
            return null;
        }).when(entityManager).refresh(any(Pago.class));

        PagoResponseDTO pago = pagoService.registrar(1, request(1, "nequi"));

        assertEquals(1, pago.getIdPago());
        assertEquals(1, pago.getIdViaje());
        assertEquals("nequi", pago.getMetodo());
        assertEquals(new BigDecimal("8400.00"), pago.getMonto());
        assertEquals("pagado", pago.getEstado());
        assertNotNull(pago.getFechaPago());
    }

    @Test
    void aceptaLosCuatroMetodos() {
        when(pagoRepository.existsByIdViaje(1)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        for (String metodo : List.of("efectivo", "tarjeta", "nequi", "daviplata")) {
            when(viajeRepository.findByIdParaActualizar(1))
                    .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

            assertEquals(metodo, pagoService.registrar(1, request(1, metodo)).getMetodo());
        }
    }

    @Test
    void metodoNoPermitidoSeRechaza() {
        for (String metodo : new String[] { "bitcoin", "NEQUI", "", null }) {
            assertThrows(ValidacionException.class, () -> pagoService.registrar(1, request(1, metodo)));
        }
        verify(viajeRepository, never()).findByIdParaActualizar(any());
        verify(pagoRepository, never()).save(any());
    }

    @Test
    void sinIdViajeSeRechaza() {
        assertThrows(ValidacionException.class, () -> pagoService.registrar(1, request(null, "nequi")));
    }

    @Test
    void pagarUnViajeNoFinalizadoSeRechaza() {
        for (EstadoViaje estado : List.of(EstadoViaje.SOLICITADO, EstadoViaje.ACEPTADO, EstadoViaje.EN_CURSO,
                EstadoViaje.CANCELADO)) {
            when(viajeRepository.findByIdParaActualizar(1))
                    .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, estado)));

            assertThrows(ConflictoException.class, () -> pagoService.registrar(1, request(1, "efectivo")));
        }
        verify(pagoRepository, never()).save(any());
    }

    @Test
    void segundoPagoDelMismoViajeSeRechaza() {
        when(viajeRepository.findByIdParaActualizar(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.existsByIdViaje(1)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> pagoService.registrar(1, request(1, "tarjeta")));
        verify(pagoRepository, never()).save(any());
    }

    @Test
    void pagarElViajeDeOtroPasajeroSeRechaza() {
        when(viajeRepository.findByIdParaActualizar(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

        assertThrows(SinPermisoException.class, () -> pagoService.registrar(4, request(1, "nequi")));
        verify(pagoRepository, never()).save(any());
    }

    @Test
    void pagarViajeQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findByIdParaActualizar(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> pagoService.registrar(1, request(99, "nequi")));
    }

    // ---------- Spec 005 T5: correo al registrar el pago ----------

    @Test
    void pagarEnviaCorreoAlPasajeroConMontoYMetodoDespuesDeGuardar() {
        when(viajeRepository.findByIdParaActualizar(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.existsByIdViaje(1)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(ViajeServiceTest.usuario(1, "Ana", "ana@correo.com")));
        when(notificationService.enviar(any(), any(), any()))
                .thenReturn(new NotificacionDTO(true, "Correo enviado a ana@correo.com"));

        PagoResponseDTO pago = pagoService.registrar(1, request(1, "nequi"));

        InOrder orden = inOrder(pagoRepository, notificationService);
        orden.verify(pagoRepository).save(any(Pago.class));
        orden.verify(notificationService).enviar("ana@correo.com", "Pago registrado",
                "Recibimos tu pago de 8400.00 con nequi.");
        assertEquals("pagado", pago.getEstado());
        assertTrue(pago.getNotificacion().isEnviado());
    }

    @Test
    void siElCorreoFallaElPagoIgualQuedaRegistrado() {
        when(viajeRepository.findByIdParaActualizar(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.existsByIdViaje(1)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(ViajeServiceTest.usuario(1, "Ana", "ana@correo.com")));
        when(notificationService.enviar(any(), any(), any()))
                .thenReturn(new NotificacionDTO(false, "No se pudo enviar el correo: el servicio de correos no respondió"));

        PagoResponseDTO pago = pagoService.registrar(1, request(1, "efectivo"));

        verify(pagoRepository).save(any(Pago.class));
        assertEquals("pagado", pago.getEstado());
        assertEquals(new BigDecimal("8400.00"), pago.getMonto());
        assertFalse(pago.getNotificacion().isEnviado());
        assertEquals("No se pudo enviar el correo: el servicio de correos no respondió",
                pago.getNotificacion().getMensaje());
    }

    @Test
    void pagoRechazadoYConsultaNoEnvianCorreo() {
        when(viajeRepository.findByIdParaActualizar(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.existsByIdViaje(1)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> pagoService.registrar(1, request(1, "tarjeta")));

        when(viajeRepository.findById(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.findByIdViaje(1)).thenReturn(Optional.of(pago()));
        assertNull(pagoService.consultar(1, 1, "pasajero").getNotificacion());
        verifyNoInteractions(notificationService);
    }

    // ---------- consultar ----------

    @Test
    void elPasajeroElConductorYElAdministradorVenElPago() {
        when(viajeRepository.findById(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.findByIdViaje(1)).thenReturn(Optional.of(pago()));

        assertEquals(1, pagoService.consultar(1, 1, "pasajero").getIdPago());
        assertEquals(1, pagoService.consultar(1, 2, "conductor").getIdPago());
        assertEquals(1, pagoService.consultar(1, 3, "administrador").getIdPago());
    }

    @Test
    void otroUsuarioNoVeElPago() {
        when(viajeRepository.findById(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));

        assertThrows(SinPermisoException.class, () -> pagoService.consultar(1, 4, "pasajero"));
        assertThrows(SinPermisoException.class, () -> pagoService.consultar(1, 7, "conductor"));
        verify(pagoRepository, never()).findByIdViaje(any());
    }

    @Test
    void viajeSinPagoLanzaNoEncontrado() {
        when(viajeRepository.findById(1))
                .thenReturn(Optional.of(ViajeServiceTest.viaje(1, 1, 2, EstadoViaje.FINALIZADO)));
        when(pagoRepository.findByIdViaje(1)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> pagoService.consultar(1, 1, "pasajero"));
    }

    @Test
    void consultarPagoDeViajeQueNoExisteLanzaNoEncontrado() {
        when(viajeRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> pagoService.consultar(99, 3, "administrador"));
    }

    // ---------- utilidades ----------

    private PagoRequestDTO request(Integer idViaje, String metodo) {
        PagoRequestDTO request = new PagoRequestDTO();
        request.setIdViaje(idViaje);
        request.setMetodo(metodo);
        return request;
    }

    private Pago pago() {
        Pago pago = new Pago();
        pago.setIdPago(1);
        pago.setIdViaje(1);
        pago.setMetodo(MetodoPago.NEQUI);
        pago.setMonto(new BigDecimal("8400.00"));
        pago.setEstado(EstadoPago.PAGADO);
        return pago;
    }
}
