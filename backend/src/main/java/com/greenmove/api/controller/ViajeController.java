package com.greenmove.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.greenmove.api.dto.AceptarViajeRequestDTO;
import com.greenmove.api.dto.CalificacionRequestDTO;
import com.greenmove.api.dto.ViajeRequestDTO;
import com.greenmove.api.dto.ViajeResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.security.RequiresRole;
import com.greenmove.api.service.ViajeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/viajes")
@RequiredArgsConstructor
public class ViajeController {
    private final ViajeService viajeService;

    /**
     * Solicita un viaje con la tarifa activa (solo pasajero).
     *
     * @return 201 con el viaje y su precio; 400 si la distancia no es válida; 409 si no hay tarifa activa
     */
    @PostMapping
    @RequiresRole({ RolEnum.PASAJERO })
    public ResponseEntity<ViajeResponseDTO> solicitar(@RequestAttribute("userId") Long userId,
            @RequestBody ViajeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(viajeService.solicitar(userId.intValue(), request));
    }

    /**
     * Lista viajes según el rol: pasajero los suyos, conductor los asignados, administrador todos.
     * Filtros opcionales: ?estado= (todos) y ?idUsuario= (solo administrador).
     */
    @GetMapping
    public ResponseEntity<List<ViajeResponseDTO>> listar(@RequestAttribute("userId") Long userId,
            @RequestAttribute("rol") String rol,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer idUsuario) {
        return ResponseEntity.ok(viajeService.listar(userId.intValue(), rol, estado, idUsuario));
    }

    /** Viajes en estado solicitado que un conductor puede aceptar (solo conductor). */
    @GetMapping("/disponibles")
    @RequiresRole({ RolEnum.CONDUCTOR })
    public ResponseEntity<List<ViajeResponseDTO>> disponibles() {
        return ResponseEntity.ok(viajeService.disponibles());
    }

    /** Detalle de un viaje (su pasajero, su conductor o el administrador). */
    @GetMapping("/{id}")
    public ResponseEntity<ViajeResponseDTO> detalle(@PathVariable Integer id,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("rol") String rol) {
        return ResponseEntity.ok(viajeService.detalle(id, userId.intValue(), rol));
    }

    /**
     * El conductor acepta un viaje solicitado con uno de sus vehículos (solo conductor).
     *
     * @return 200 con el viaje aceptado; 403 si el vehículo es de otro; 409 si el viaje no está solicitado
     */
    @PatchMapping("/{id}/aceptar")
    @RequiresRole({ RolEnum.CONDUCTOR })
    public ResponseEntity<ViajeResponseDTO> aceptar(@PathVariable Integer id,
            @RequestAttribute("userId") Long userId,
            @RequestBody AceptarViajeRequestDTO request) {
        return ResponseEntity.ok(viajeService.aceptar(id, userId.intValue(), request));
    }

    /** El conductor del viaje lo inicia: aceptado -> en_curso (409 si se salta un paso). */
    @PatchMapping("/{id}/iniciar")
    @RequiresRole({ RolEnum.CONDUCTOR })
    public ResponseEntity<ViajeResponseDTO> iniciar(@PathVariable Integer id,
            @RequestAttribute("userId") Long userId) {
        return ResponseEntity.ok(viajeService.iniciar(id, userId.intValue()));
    }

    /** El conductor del viaje lo finaliza: en_curso -> finalizado (409 si se salta un paso). */
    @PatchMapping("/{id}/finalizar")
    @RequiresRole({ RolEnum.CONDUCTOR })
    public ResponseEntity<ViajeResponseDTO> finalizar(@PathVariable Integer id,
            @RequestAttribute("userId") Long userId) {
        return ResponseEntity.ok(viajeService.finalizar(id, userId.intValue()));
    }

    /** El pasajero o el conductor del viaje lo cancela, mientras no esté finalizado (409 si lo está). */
    @PatchMapping("/{id}/cancelar")
    @RequiresRole({ RolEnum.PASAJERO, RolEnum.CONDUCTOR })
    public ResponseEntity<ViajeResponseDTO> cancelar(@PathVariable Integer id,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("rol") String rol) {
        return ResponseEntity.ok(viajeService.cancelar(id, userId.intValue(), rol));
    }

    /**
     * El pasajero del viaje lo califica de 1 a 5, con comentario opcional (solo pasajero).
     *
     * @return 200 con el viaje; 400 fuera de rango; 403 viaje de otro pasajero;
     *         409 si no está finalizado o ya fue calificado
     */
    @PostMapping("/{id}/calificacion")
    @RequiresRole({ RolEnum.PASAJERO })
    public ResponseEntity<ViajeResponseDTO> calificar(@PathVariable Integer id,
            @RequestAttribute("userId") Long userId,
            @RequestBody CalificacionRequestDTO request) {
        return ResponseEntity.ok(viajeService.calificar(id, userId.intValue(), request));
    }
}
