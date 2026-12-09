package com.greenmove.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greenmove.api.dto.PagoRequestDTO;
import com.greenmove.api.dto.PagoResponseDTO;
import com.greenmove.api.entity.Pago;
import com.greenmove.api.entity.Usuario;
import com.greenmove.api.entity.Viaje;
import com.greenmove.api.enums.EstadoPago;
import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.enums.MetodoPago;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.SinPermisoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.PagoRepository;
import com.greenmove.api.repository.UsuarioRepository;
import com.greenmove.api.repository.ViajeRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ViajeRepository viajeRepository;
    private final EntityManager entityManager;
    private final UsuarioRepository usuarioRepository;
    private final NotificationService notificationService;

    /**
     * El pasajero paga un viaje finalizado. El monto es el precio del viaje y el pago
     * queda en estado pagado (no hay pasarela de pago real).
     * El viaje se lee con FOR UPDATE para que dos pagos al mismo tiempo no pasen los dos;
     * además, id_viaje es UNIQUE en la tabla pagos.
     * Después de guardar, envía un correo al pasajero con el monto y el método (spec 005);
     * si el correo falla, el pago igual queda registrado y la respuesta trae notificacion.enviado = false.
     *
     * @param idPasajero id del pasajero (sale del token)
     * @throws ValidacionException   si falta idViaje o el método no es válido
     * @throws NoEncontradoException si el viaje no existe
     * @throws SinPermisoException   si no es el pasajero del viaje
     * @throws ConflictoException    si el viaje no está finalizado o ya tiene un pago
     */
    @Transactional
    public PagoResponseDTO registrar(Integer idPasajero, PagoRequestDTO request) {
        if (request.getIdViaje() == null) {
            throw new ValidacionException("El campo idViaje es obligatorio");
        }
        MetodoPago metodo = metodoValido(request.getMetodo());

        Viaje viaje = viajeRepository.findByIdParaActualizar(request.getIdViaje())
                .orElseThrow(() -> new NoEncontradoException("Viaje no encontrado"));
        if (!idPasajero.equals(viaje.getIdPasajero())) {
            throw new SinPermisoException("Solo el pasajero del viaje puede pagarlo");
        }
        if (viaje.getEstado() != EstadoViaje.FINALIZADO) {
            throw new ConflictoException("Solo se puede pagar un viaje finalizado (estado actual: "
                    + viaje.getEstado().getValor() + ")");
        }
        if (pagoRepository.existsByIdViaje(viaje.getIdViaje())) {
            throw new ConflictoException("El viaje ya tiene un pago");
        }

        Pago pago = new Pago();
        pago.setIdViaje(viaje.getIdViaje());
        pago.setMetodo(metodo);
        pago.setMonto(viaje.getPrecio());
        pago.setEstado(EstadoPago.PAGADO);
        Pago guardado = pagoRepository.save(pago);

        // fecha_pago la pone la base (DEFAULT CURRENT_TIMESTAMP): se vuelve a leer para devolverla
        entityManager.refresh(guardado);
        PagoResponseDTO respuesta = PagoResponseDTO.from(guardado);

        String correo = usuarioRepository.findById(viaje.getIdPasajero()).map(Usuario::getCorreo).orElse(null);
        respuesta.setNotificacion(notificationService.enviar(correo, "Pago registrado",
                "Recibimos tu pago de " + guardado.getMonto().toPlainString() + " con " + metodo.getValor() + "."));
        return respuesta;
    }

    /**
     * Pago de un viaje. Lo ven el pasajero del viaje, su conductor y el administrador.
     *
     * @throws NoEncontradoException si el viaje no existe o no tiene pago
     * @throws SinPermisoException   si el usuario no puede ver ese viaje
     */
    @Transactional(readOnly = true)
    public PagoResponseDTO consultar(Integer idViaje, Integer idUsuario, String rol) {
        Viaje viaje = viajeRepository.findById(idViaje)
                .orElseThrow(() -> new NoEncontradoException("Viaje no encontrado"));
        boolean puedeVer = switch (RolEnum.fromValor(rol)) {
            case ADMINISTRADOR -> true;
            case PASAJERO -> idUsuario.equals(viaje.getIdPasajero());
            case CONDUCTOR -> idUsuario.equals(viaje.getIdConductor());
        };
        if (!puedeVer) {
            throw new SinPermisoException("No tienes permiso para ver el pago de este viaje");
        }
        return pagoRepository.findByIdViaje(idViaje)
                .map(PagoResponseDTO::from)
                .orElseThrow(() -> new NoEncontradoException("El viaje no tiene pago"));
    }

    private MetodoPago metodoValido(String metodo) {
        try {
            return MetodoPago.fromValor(metodo);
        } catch (IllegalArgumentException e) {
            throw new ValidacionException("Método de pago no válido. Usa: efectivo, tarjeta, nequi o daviplata");
        }
    }
}
