package com.greenmove.api.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greenmove.api.dto.AceptarViajeRequestDTO;
import com.greenmove.api.dto.CalificacionRequestDTO;
import com.greenmove.api.dto.NotificacionDTO;
import com.greenmove.api.dto.ViajeRequestDTO;
import com.greenmove.api.dto.ViajeResponseDTO;
import com.greenmove.api.entity.Tarifa;
import com.greenmove.api.entity.Usuario;
import com.greenmove.api.entity.Vehiculo;
import com.greenmove.api.entity.Viaje;
import com.greenmove.api.enums.EstadoViaje;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.NoEncontradoException;
import com.greenmove.api.exception.SinPermisoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.TarifaRepository;
import com.greenmove.api.repository.UsuarioRepository;
import com.greenmove.api.repository.VehiculoRepository;
import com.greenmove.api.repository.ViajeRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ViajeService {

    // distancia_km es DECIMAL(6,2): el máximo que cabe es 9999.99
    private static final BigDecimal DISTANCIA_MAXIMA = new BigDecimal("9999.99");

    private final ViajeRepository viajeRepository;
    private final TarifaRepository tarifaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final EntityManager entityManager;
    private final UsuarioRepository usuarioRepository;
    private final NotificationService notificationService;

    /**
     * Solicita un viaje con la tarifa activa. El precio lo calcula la base de datos
     * con el procedimiento calcular_precio_viaje.
     *
     * @param idPasajero id del pasajero (sale del token)
     * @throws ValidacionException si falta origen o destino, o la distancia no es mayor que 0
     * @throws ConflictoException  si no hay una tarifa activa
     */
    @Transactional
    public ViajeResponseDTO solicitar(Integer idPasajero, ViajeRequestDTO request) {
        String origen = texto(request.getOrigen(), "origen");
        String destino = texto(request.getDestino(), "destino");
        BigDecimal distancia = request.getDistanciaKm();
        if (distancia == null) {
            throw new ValidacionException("El campo distanciaKm es obligatorio");
        }
        if (distancia.signum() <= 0) {
            throw new ValidacionException("La distancia debe ser mayor que 0");
        }
        if (distancia.compareTo(DISTANCIA_MAXIMA) > 0) {
            throw new ValidacionException("La distancia máxima es " + DISTANCIA_MAXIMA + " km");
        }

        Tarifa tarifa = tarifaRepository.findFirstByActivaTrue()
                .orElseThrow(() -> new ConflictoException("No hay una tarifa activa"));

        Viaje viaje = new Viaje();
        viaje.setIdPasajero(idPasajero);
        viaje.setIdTarifa(tarifa.getIdTarifa());
        viaje.setOrigen(origen);
        viaje.setDestino(destino);
        viaje.setDistanciaKm(distancia);
        viaje.setPrecio(BigDecimal.ZERO); // lo reemplaza el procedimiento
        viaje.setEstado(EstadoViaje.SOLICITADO);
        Viaje guardado = viajeRepository.save(viaje);

        viajeRepository.calcularPrecioViaje(guardado.getIdViaje(), distancia);

        // El procedimiento cambió la fila en la base: se vuelve a leer para tener el precio (y la fecha)
        entityManager.refresh(guardado);
        return ViajeResponseDTO.from(guardado);
    }

    /**
     * Lista viajes según el rol: el pasajero ve los suyos, el conductor los que tiene asignados
     * y el administrador todos (o los de un usuario, como pasajero o como conductor).
     *
     * @param idUsuario       id del usuario (sale del token)
     * @param rol             rol del usuario (sale del token)
     * @param estado          filtro opcional por estado (en minúsculas, por ejemplo en_curso)
     * @param filtroIdUsuario filtro opcional por usuario, solo para el administrador
     * @throws ValidacionException si el estado no es válido
     * @throws SinPermisoException si alguien que no es administrador filtra por usuario
     */
    @Transactional(readOnly = true)
    public List<ViajeResponseDTO> listar(Integer idUsuario, String rol, String estado, Integer filtroIdUsuario) {
        EstadoViaje filtroEstado = estado == null || estado.isBlank() ? null : estadoValido(estado);
        RolEnum rolUsuario = RolEnum.fromValor(rol);

        if (filtroIdUsuario != null && rolUsuario != RolEnum.ADMINISTRADOR) {
            throw new SinPermisoException("Solo el administrador puede filtrar por usuario");
        }

        List<Viaje> viajes = switch (rolUsuario) {
            case PASAJERO -> viajeRepository.findByIdPasajeroOrderByIdViajeDesc(idUsuario);
            case CONDUCTOR -> viajeRepository.findByIdConductorOrderByIdViajeDesc(idUsuario);
            case ADMINISTRADOR -> filtroIdUsuario == null
                    ? viajeRepository.findAllByOrderByIdViajeDesc()
                    : viajeRepository.findByIdPasajeroOrIdConductorOrderByIdViajeDesc(filtroIdUsuario,
                            filtroIdUsuario);
        };

        return viajes.stream()
                .filter(viaje -> filtroEstado == null || viaje.getEstado() == filtroEstado)
                .map(ViajeResponseDTO::from)
                .toList();
    }

    /**
     * Viajes en estado solicitado, que cualquier conductor puede aceptar (los más antiguos primero).
     */
    @Transactional(readOnly = true)
    public List<ViajeResponseDTO> disponibles() {
        return viajeRepository.findByEstadoOrderByIdViajeAsc(EstadoViaje.SOLICITADO).stream()
                .map(ViajeResponseDTO::from)
                .toList();
    }

    /**
     * Detalle de un viaje. Lo ven su pasajero, su conductor y el administrador.
     * Un conductor también ve los viajes solicitados, para decidir si los acepta.
     *
     * @throws NoEncontradoException si el viaje no existe
     * @throws SinPermisoException   si el usuario no puede ver ese viaje
     */
    @Transactional(readOnly = true)
    public ViajeResponseDTO detalle(Integer idViaje, Integer idUsuario, String rol) {
        Viaje viaje = buscar(idViaje);
        boolean puedeVer = switch (RolEnum.fromValor(rol)) {
            case ADMINISTRADOR -> true;
            case PASAJERO -> idUsuario.equals(viaje.getIdPasajero());
            case CONDUCTOR -> idUsuario.equals(viaje.getIdConductor()) || viaje.getEstado() == EstadoViaje.SOLICITADO;
        };
        if (!puedeVer) {
            throw new SinPermisoException("No tienes permiso para ver este viaje");
        }
        return ViajeResponseDTO.from(viaje);
    }

    /**
     * El conductor acepta un viaje solicitado con uno de sus vehículos.
     * La fila del viaje se bloquea mientras dura la transacción, para que dos conductores
     * no lo acepten a la vez.
     * Después de guardar, envía un correo al pasajero (spec 005); si el correo falla,
     * el viaje igual queda aceptado y la respuesta trae notificacion.enviado = false.
     *
     * @param idConductor id del conductor (sale del token)
     * @throws ValidacionException   si no se envía idVehiculo
     * @throws NoEncontradoException si el viaje o el vehículo no existen
     * @throws ConflictoException    si el viaje no está en estado solicitado
     * @throws SinPermisoException   si el vehículo es de otro conductor
     */
    @Transactional
    public ViajeResponseDTO aceptar(Integer idViaje, Integer idConductor, AceptarViajeRequestDTO request) {
        if (request.getIdVehiculo() == null) {
            throw new ValidacionException("El campo idVehiculo es obligatorio");
        }

        Viaje viaje = buscarParaActualizar(idViaje);
        if (viaje.getEstado() != EstadoViaje.SOLICITADO) {
            throw new ConflictoException("Solo se puede aceptar un viaje en estado solicitado (estado actual: "
                    + viaje.getEstado().getValor() + ")");
        }

        Vehiculo vehiculo = vehiculoRepository.findById(request.getIdVehiculo())
                .orElseThrow(() -> new NoEncontradoException("Vehículo no encontrado"));
        if (!idConductor.equals(vehiculo.getIdConductor())) {
            throw new SinPermisoException("El vehículo no pertenece a este conductor");
        }

        viaje.setIdConductor(idConductor);
        viaje.setIdVehiculo(vehiculo.getIdVehiculo());
        viaje.setEstado(EstadoViaje.ACEPTADO);
        ViajeResponseDTO respuesta = ViajeResponseDTO.from(viajeRepository.save(viaje));

        String conductor = usuarioRepository.findById(idConductor).map(Usuario::getNombre).orElse("tu conductor");
        respuesta.setNotificacion(notificarPasajero(viaje.getIdPasajero(), "Tu viaje fue aceptado",
                "Tu viaje de " + viaje.getOrigen() + " a " + viaje.getDestino() + " fue aceptado por " + conductor + "."));
        return respuesta;
    }

    /**
     * El conductor del viaje lo inicia: aceptado -> en_curso.
     *
     * @throws NoEncontradoException si el viaje no existe
     * @throws SinPermisoException   si no es el conductor del viaje
     * @throws ConflictoException    si el viaje no está aceptado
     */
    @Transactional
    public ViajeResponseDTO iniciar(Integer idViaje, Integer idConductor) {
        return avanzarPorConductor(idViaje, idConductor, EstadoViaje.ACEPTADO, EstadoViaje.EN_CURSO, "iniciar");
    }

    /**
     * El conductor del viaje lo finaliza: en_curso -> finalizado.
     * Después de guardar, envía un correo al pasajero con origen, destino y precio (spec 005);
     * si el correo falla, el viaje igual queda finalizado y la respuesta trae notificacion.enviado = false.
     *
     * @throws NoEncontradoException si el viaje no existe
     * @throws SinPermisoException   si no es el conductor del viaje
     * @throws ConflictoException    si el viaje no está en curso
     */
    @Transactional
    public ViajeResponseDTO finalizar(Integer idViaje, Integer idConductor) {
        ViajeResponseDTO respuesta = avanzarPorConductor(idViaje, idConductor, EstadoViaje.EN_CURSO,
                EstadoViaje.FINALIZADO, "finalizar");
        respuesta.setNotificacion(notificarPasajero(respuesta.getIdPasajero(), "Tu viaje finalizó",
                "Tu viaje de " + respuesta.getOrigen() + " a " + respuesta.getDestino() + " finalizó. Precio: "
                        + respuesta.getPrecio().toPlainString() + "."));
        return respuesta;
    }

    /**
     * El pasajero o el conductor del viaje lo cancela, mientras no esté finalizado.
     *
     * @param idUsuario id del usuario (sale del token)
     * @param rol       pasajero o conductor (sale del token)
     * @throws NoEncontradoException si el viaje no existe
     * @throws SinPermisoException   si el usuario no es el pasajero ni el conductor del viaje
     * @throws ConflictoException    si el viaje ya está finalizado o cancelado
     */
    @Transactional
    public ViajeResponseDTO cancelar(Integer idViaje, Integer idUsuario, String rol) {
        Viaje viaje = buscarParaActualizar(idViaje);
        boolean esDelViaje = switch (RolEnum.fromValor(rol)) {
            case PASAJERO -> idUsuario.equals(viaje.getIdPasajero());
            case CONDUCTOR -> idUsuario.equals(viaje.getIdConductor());
            case ADMINISTRADOR -> false;
        };
        if (!esDelViaje) {
            throw new SinPermisoException("Solo el pasajero o el conductor del viaje pueden cancelarlo");
        }
        if (viaje.getEstado() == EstadoViaje.FINALIZADO) {
            throw new ConflictoException("No se puede cancelar un viaje finalizado");
        }
        if (viaje.getEstado() == EstadoViaje.CANCELADO) {
            throw new ConflictoException("El viaje ya está cancelado");
        }
        viaje.setEstado(EstadoViaje.CANCELADO);
        return ViajeResponseDTO.from(viajeRepository.save(viaje));
    }

    /**
     * El pasajero del viaje lo califica de 1 a 5 (con comentario opcional), solo si está
     * finalizado y solo una vez.
     *
     * @param idPasajero id del pasajero (sale del token)
     * @throws ValidacionException   si la calificación no está entre 1 y 5 o el comentario es muy largo
     * @throws NoEncontradoException si el viaje no existe
     * @throws SinPermisoException   si no es el pasajero del viaje
     * @throws ConflictoException    si el viaje no está finalizado o ya fue calificado
     */
    @Transactional
    public ViajeResponseDTO calificar(Integer idViaje, Integer idPasajero, CalificacionRequestDTO request) {
        Integer calificacion = request.getCalificacion();
        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new ValidacionException("La calificación debe ser un número de 1 a 5");
        }
        String comentario = request.getComentario() == null || request.getComentario().isBlank()
                ? null
                : request.getComentario().trim();
        if (comentario != null && comentario.length() > 255) {
            throw new ValidacionException("El comentario admite máximo 255 caracteres");
        }

        Viaje viaje = buscarParaActualizar(idViaje);
        if (!idPasajero.equals(viaje.getIdPasajero())) {
            throw new SinPermisoException("Solo el pasajero del viaje puede calificarlo");
        }
        if (viaje.getEstado() != EstadoViaje.FINALIZADO) {
            throw new ConflictoException("Solo se puede calificar un viaje finalizado (estado actual: "
                    + viaje.getEstado().getValor() + ")");
        }
        if (viaje.getCalificacion() != null) {
            throw new ConflictoException("El viaje ya fue calificado");
        }

        viaje.setCalificacion(calificacion);
        viaje.setComentario(comentario);
        return ViajeResponseDTO.from(viajeRepository.save(viaje));
    }

    private ViajeResponseDTO avanzarPorConductor(Integer idViaje, Integer idConductor, EstadoViaje desde,
            EstadoViaje hasta, String accion) {
        Viaje viaje = buscarParaActualizar(idViaje);
        if (!idConductor.equals(viaje.getIdConductor())) {
            throw new SinPermisoException("Solo el conductor del viaje puede " + accion + "lo");
        }
        if (viaje.getEstado() != desde) {
            throw new ConflictoException("Solo se puede " + accion + " un viaje en estado " + desde.getValor()
                    + " (estado actual: " + viaje.getEstado().getValor() + ")");
        }
        viaje.setEstado(hasta);
        return ViajeResponseDTO.from(viajeRepository.save(viaje));
    }

    /**
     * Envía un correo al pasajero del viaje con NotificationService, que nunca lanza errores.
     */
    private NotificacionDTO notificarPasajero(Integer idPasajero, String asunto, String mensaje) {
        String correo = usuarioRepository.findById(idPasajero).map(Usuario::getCorreo).orElse(null);
        return notificationService.enviar(correo, asunto, mensaje);
    }

    /**
     * Lee el viaje bloqueando su fila hasta que termine la transacción (SELECT ... FOR UPDATE),
     * para que dos cambios de estado al mismo tiempo no se pisen.
     */
    private Viaje buscarParaActualizar(Integer idViaje) {
        return viajeRepository.findByIdParaActualizar(idViaje)
                .orElseThrow(() -> new NoEncontradoException("Viaje no encontrado"));
    }

    private Viaje buscar(Integer idViaje) {
        return viajeRepository.findById(idViaje)
                .orElseThrow(() -> new NoEncontradoException("Viaje no encontrado"));
    }

    private EstadoViaje estadoValido(String estado) {
        try {
            return EstadoViaje.fromValor(estado);
        } catch (IllegalArgumentException e) {
            throw new ValidacionException(
                    "Estado no válido. Usa: solicitado, aceptado, en_curso, finalizado o cancelado");
        }
    }

    private String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio");
        }
        String limpio = valor.trim();
        if (limpio.length() > 255) {
            throw new ValidacionException("El campo " + campo + " admite máximo 255 caracteres");
        }
        return limpio;
    }
}
